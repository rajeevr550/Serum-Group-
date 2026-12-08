package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CbcCalculator
import com.example.model.CbcReportInput
import com.example.model.LabWorkspaceDoc
import com.example.model.ReportQueryHelper
import com.example.model.SyncedLabReport
import com.example.model.UserWorkspaceDoc
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class LabReportsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun generatePersonalLabCode(uid: String): String {
        val safe = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.ROOT)
        val suffix = safe.take(6).ifEmpty { "000001" }
        return "LAB-$suffix"
    }

    suspend fun ensureWorkspaceReady(
        displayName: String,
        defaultLabName: String
    ): Result<LabWorkspaceDoc> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val safeName = displayName.trim().take(120)
            val safeLabName = defaultLabName.trim().ifEmpty { "SERUM GROUP" }.take(120)

            var activeLabId = userSnap.toObject(UserWorkspaceDoc::class.java)?.activeLabId.orEmpty()
            if (activeLabId.isBlank()) {
                activeLabId = generatePersonalLabCode(uid)
            }

            // Ensure target lab exists and user is a member; fall back to personal lab if needed
            val labDoc = ensureLabExists(uid, activeLabId, safeLabName)
            activeLabId = labDoc.id

            if (!userSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "activeLabId" to activeLabId,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            } else if (userSnap.getString("activeLabId") != activeLabId) {
                userRef.update(
                    mapOf(
                        "activeLabId" to activeLabId,
                        "displayName" to safeName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(labDoc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    private suspend fun ensureLabExists(
        uid: String,
        preferredLabId: String,
        defaultLabName: String
    ): LabWorkspaceDoc {
        val candidateId = sanitizeLabCode(preferredLabId).ifBlank { generatePersonalLabCode(uid) }
        val labRef = db.collection("labs").document(candidateId)
        try {
            val snap = labRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    LabWorkspaceDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null && uid in existing.memberUids) {
                    return existing
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Document may belong to someone else or not exist yet — create personal lab below
        }

        val personalId = generatePersonalLabCode(uid)
        val personalRef = db.collection("labs").document(personalId)
        try {
            val personalSnap = personalRef.get().await()
            if (personalSnap.exists()) {
                val existing = personalSnap.toObject(
                    LabWorkspaceDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null && uid in existing.memberUids) {
                    return existing
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Will create personal lab below
        }

        val finalId = if (personalId == candidateId) personalId else "LAB-${uid.take(10)}"
        val createRef = db.collection("labs").document(finalId)
        val createPayload = mapOf(
            "ownerId" to uid,
            "labName" to defaultLabName.trim().ifEmpty { "SERUM GROUP" }.take(120),
            "memberUids" to listOf(uid),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        createRef.set(createPayload).await()
        return LabWorkspaceDoc(
            id = finalId,
            ownerId = uid,
            labName = defaultLabName.trim().ifEmpty { "SERUM GROUP" }.take(120),
            memberUids = listOf(uid)
        )
    }

    fun observeUserLabs(userId: String): Flow<List<LabWorkspaceDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "labs"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LabWorkspaceDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserWorkspace(userId: String): Flow<UserWorkspaceDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            UserWorkspaceDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeReports(userId: String): Flow<List<SyncedLabReport>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "lab_reports"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SyncedLabReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<SyncedLabReport> { it.reportDateIso }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveReport(
        lab: LabWorkspaceDoc,
        input: CbcReportInput,
        existingReportId: String?
    ): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("User must be signed in with Google."))
        val safeLabId = sanitizeLabCode(lab.id)
        if (safeLabId.isBlank()) {
            return Result.failure(IllegalArgumentException("Active lab workspace is not ready yet."))
        }
        val cleanName = input.patientName.trim().ifEmpty { "Unnamed Patient" }.take(120)
        val cleanReferredBy = input.referredBy.trim().replace(Regex("\\s+"), " ").take(120)
        val cleanCode = input.patientCode.trim().take(60)
        val cleanAge = input.age.trim().take(20)
        val cleanSex = input.sex.trim().ifEmpty { "Male" }.take(20)
        val cleanReceived = input.receivedOn.trim().take(20)
        val cleanReported = input.reportedOn.trim().take(20)
        val reportDateIso = ReportQueryHelper.parseDisplayDateToIso(cleanReported)
        val activePanels = CbcCalculator.activePanels(input).map { it.name }.take(12)
        val sanitizedValues = input.values
            .filter { (k, v) -> k.isNotBlank() && v.isNotBlank() }
            .entries
            .take(120)
            .associate { (k, v) -> k.take(40) to v.trim().take(120) }
        val abnormalCount = CbcCalculator.countAbnormalFlags(input).coerceIn(0, 200).toLong()
        val members = (lab.memberUids + uid).distinct().take(10)

        val isUpdate = !existingReportId.isNullOrBlank()
        val docRef = if (!existingReportId.isNullOrBlank()) {
            db.collection("lab_reports").document(existingReportId)
        } else {
            db.collection("lab_reports").document()
        }
        val docPath = docRef.path

        return try {
            if (isUpdate) {
                val updatePayload = mapOf(
                    "memberUids" to members,
                    "patientName" to cleanName,
                    "patientNameLower" to cleanName.lowercase(Locale.ROOT),
                    "age" to cleanAge,
                    "sex" to cleanSex,
                    "referredBy" to cleanReferredBy,
                    "referredByNormalized" to ReportQueryHelper.normalizeDoctorName(cleanReferredBy),
                    "patientCode" to cleanCode,
                    "receivedOn" to cleanReceived,
                    "reportedOn" to cleanReported,
                    "reportDateIso" to reportDateIso,
                    "panels" to activePanels,
                    "values" to sanitizedValues,
                    "abnormalCount" to abnormalCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "labId" to safeLabId,
                    "createdByUid" to uid,
                    "memberUids" to members,
                    "patientName" to cleanName,
                    "patientNameLower" to cleanName.lowercase(Locale.ROOT),
                    "age" to cleanAge,
                    "sex" to cleanSex,
                    "referredBy" to cleanReferredBy,
                    "referredByNormalized" to ReportQueryHelper.normalizeDoctorName(cleanReferredBy),
                    "patientCode" to cleanCode,
                    "receivedOn" to cleanReceived,
                    "reportedOn" to cleanReported,
                    "reportDateIso" to reportDateIso,
                    "panels" to activePanels,
                    "values" to sanitizedValues,
                    "abnormalCount" to abnormalCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteReport(reportId: String): Result<Unit> {
        val docPath = "lab_reports/$reportId"
        return try {
            requireUserId()
            require(reportId.isNotBlank()) { "Report ID cannot be blank" }
            db.collection("lab_reports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinLabByCode(rawCode: String): Result<LabWorkspaceDoc> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val code = sanitizeLabCode(rawCode)
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid Lab Sync Code (e.g. LAB-XXXXXX)"))
        }
        val labPath = "labs/$code"
        return try {
            val labRef = db.collection("labs").document(code)
            // First try adding uid via Action 2 (Join); if already a member, read directly
            var alreadyMember = false
            try {
                val existingSnap = labRef.get().await()
                if (existingSnap.exists()) {
                    val existingLab = existingSnap.toObject(
                        LabWorkspaceDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (existingLab != null && uid in existingLab.memberUids) {
                        alreadyMember = true
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Expected PERMISSION_DENIED before joining; proceed to Action 2 Join update
            }

            if (!alreadyMember) {
                labRef.update(
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val joinedSnap = labRef.get().await()
            val joinedLab = joinedSnap.toObject(
                LabWorkspaceDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Lab workspace not found for code $code"))

            db.collection("users").document(uid).update(
                mapOf(
                    "activeLabId" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(joinedLab)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, labPath)
            val friendly = when {
                e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.NOT_FOUND ->
                    "Lab Sync Code '$code' not found. Please check the code on Device 1."
                e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Could not join lab '$code'. Check the code or member limit (max 10)."
                else -> e.localizedMessage ?: "Failed to join lab"
            }
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    suspend fun switchActiveLab(labId: String): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val code = sanitizeLabCode(labId)
        val userPath = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "activeLabId" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    /**
     * When a new staff device joins the lab workspace, backfill memberUids onto existing lab reports
     * so all connected devices immediately see full history too.
     */
    suspend fun syncMembersToExistingReports(
        lab: LabWorkspaceDoc,
        reports: List<SyncedLabReport>
    ): Result<Int> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success(0)
        if (lab.memberUids.size <= 1) return Result.success(0)
        val targetMembers = lab.memberUids.distinct().take(10)
        val outdated = reports.filter { report ->
            report.labId == lab.id &&
                uid in report.memberUids &&
                !report.memberUids.containsAll(targetMembers)
        }
        if (outdated.isEmpty()) return Result.success(0)

        var updatedCount = 0
        return try {
            outdated.forEach { report ->
                val merged = (report.memberUids + targetMembers).distinct().take(10)
                db.collection("lab_reports").document(report.id).update(
                    mapOf(
                        "memberUids" to merged,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                updatedCount++
            }
            Result.success(updatedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "lab_reports")
            Result.failure(e)
        }
    }

    companion object {
        fun sanitizeLabCode(raw: String): String {
            return raw.trim()
                .uppercase(Locale.ROOT)
                .filter { it.isLetterOrDigit() || it == '-' || it == '_' }
                .take(128)
        }
    }
}
