package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LabProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.labDataStore: DataStore<Preferences> by preferencesDataStore(name = "lab_profile_prefs")

class LabPreferencesRepository(private val context: Context) {

    private object Keys {
        val LAB_NAME = stringPreferencesKey("lab_name")
        val AUTH_LINE = stringPreferencesKey("auth_line")
        val CENTRE_SUBTITLE = stringPreferencesKey("centre_subtitle")
        val ADDRESS = stringPreferencesKey("address")
        val MOBILE = stringPreferencesKey("mobile")
        val WISH_LINE = stringPreferencesKey("wish_line")
        val COLLECTION_NOTE = stringPreferencesKey("collection_note")
        val TECHNICIAN_LABEL = stringPreferencesKey("technician_label")
        val CENTER_DOCTOR_NAME = stringPreferencesKey("center_doctor_name")
        val CENTER_DOCTOR_QUAL = stringPreferencesKey("center_doctor_qual")
        val RIGHT_DOCTOR_NAME = stringPreferencesKey("right_doctor_name")
        val RIGHT_DOCTOR_QUAL = stringPreferencesKey("right_doctor_qual")
        val RIGHT_DOCTOR_REG = stringPreferencesKey("right_doctor_reg")
        val RIGHT_ROLE_LABEL = stringPreferencesKey("right_role_label")
        val FOOTER_BADGE = stringPreferencesKey("footer_badge")
        val FOOTER_TAGLINE = stringPreferencesKey("footer_tagline")
        val DISCLAIMER = stringPreferencesKey("disclaimer")
        val SHOW_HEADER = booleanPreferencesKey("show_header")
        val SHOW_FOOTER = booleanPreferencesKey("show_footer")
        val SHOW_SIGNATURE = booleanPreferencesKey("show_signature")
        val REPORT_IN_HINDI = booleanPreferencesKey("report_in_hindi")
        val AUTO_CALC_ENABLED = booleanPreferencesKey("auto_calc_enabled")
        val LOGO_IMAGE_PATH = stringPreferencesKey("logo_image_path")
        val SIGNATURE_IMAGE_PATH = stringPreferencesKey("signature_image_path")
        val CUSTOM_RATES_ENCODED = stringPreferencesKey("custom_rates_encoded")
        val HEADER_OFFSET_MM = intPreferencesKey("header_offset_mm")
    }

    private val defaultProfile = LabProfile()

    val labProfileFlow: Flow<LabProfile> = context.labDataStore.data.map { prefs ->
        LabProfile(
            labName = prefs[Keys.LAB_NAME] ?: defaultProfile.labName,
            authLine = prefs[Keys.AUTH_LINE] ?: defaultProfile.authLine,
            centreSubtitle = prefs[Keys.CENTRE_SUBTITLE] ?: defaultProfile.centreSubtitle,
            address = prefs[Keys.ADDRESS] ?: defaultProfile.address,
            mobile = prefs[Keys.MOBILE] ?: defaultProfile.mobile,
            wishLine = prefs[Keys.WISH_LINE] ?: defaultProfile.wishLine,
            collectionNote = prefs[Keys.COLLECTION_NOTE] ?: defaultProfile.collectionNote,
            technicianLabel = prefs[Keys.TECHNICIAN_LABEL] ?: defaultProfile.technicianLabel,
            centerDoctorName = prefs[Keys.CENTER_DOCTOR_NAME] ?: defaultProfile.centerDoctorName,
            centerDoctorQualification = prefs[Keys.CENTER_DOCTOR_QUAL] ?: defaultProfile.centerDoctorQualification,
            rightDoctorName = prefs[Keys.RIGHT_DOCTOR_NAME] ?: defaultProfile.rightDoctorName,
            rightDoctorQualification = prefs[Keys.RIGHT_DOCTOR_QUAL] ?: defaultProfile.rightDoctorQualification,
            rightDoctorReg = prefs[Keys.RIGHT_DOCTOR_REG] ?: defaultProfile.rightDoctorReg,
            rightRoleLabel = prefs[Keys.RIGHT_ROLE_LABEL] ?: defaultProfile.rightRoleLabel,
            footerBadge = prefs[Keys.FOOTER_BADGE] ?: defaultProfile.footerBadge,
            footerTagline = prefs[Keys.FOOTER_TAGLINE] ?: defaultProfile.footerTagline,
            disclaimer = prefs[Keys.DISCLAIMER] ?: defaultProfile.disclaimer,
            showHeader = prefs[Keys.SHOW_HEADER] ?: defaultProfile.showHeader,
            showFooter = prefs[Keys.SHOW_FOOTER] ?: defaultProfile.showFooter,
            showSignature = prefs[Keys.SHOW_SIGNATURE] ?: defaultProfile.showSignature,
            reportInHindi = prefs[Keys.REPORT_IN_HINDI] ?: defaultProfile.reportInHindi,
            logoImagePath = prefs[Keys.LOGO_IMAGE_PATH] ?: defaultProfile.logoImagePath,
            signatureImagePath = prefs[Keys.SIGNATURE_IMAGE_PATH] ?: defaultProfile.signatureImagePath,
            customRatesEncoded = prefs[Keys.CUSTOM_RATES_ENCODED] ?: defaultProfile.customRatesEncoded,
            headerOffsetMm = (prefs[Keys.HEADER_OFFSET_MM] ?: defaultProfile.headerOffsetMm).coerceIn(-12, 45)
        )
    }

    val autoCalcEnabledFlow: Flow<Boolean> = context.labDataStore.data.map { prefs ->
        prefs[Keys.AUTO_CALC_ENABLED] ?: true
    }

    suspend fun saveLabProfile(profile: LabProfile) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.LAB_NAME] = profile.labName
            prefs[Keys.AUTH_LINE] = profile.authLine
            prefs[Keys.CENTRE_SUBTITLE] = profile.centreSubtitle
            prefs[Keys.ADDRESS] = profile.address
            prefs[Keys.MOBILE] = profile.mobile
            prefs[Keys.WISH_LINE] = profile.wishLine
            prefs[Keys.COLLECTION_NOTE] = profile.collectionNote
            prefs[Keys.TECHNICIAN_LABEL] = profile.technicianLabel
            prefs[Keys.CENTER_DOCTOR_NAME] = profile.centerDoctorName
            prefs[Keys.CENTER_DOCTOR_QUAL] = profile.centerDoctorQualification
            prefs[Keys.RIGHT_DOCTOR_NAME] = profile.rightDoctorName
            prefs[Keys.RIGHT_DOCTOR_QUAL] = profile.rightDoctorQualification
            prefs[Keys.RIGHT_DOCTOR_REG] = profile.rightDoctorReg
            prefs[Keys.RIGHT_ROLE_LABEL] = profile.rightRoleLabel
            prefs[Keys.FOOTER_BADGE] = profile.footerBadge
            prefs[Keys.FOOTER_TAGLINE] = profile.footerTagline
            prefs[Keys.DISCLAIMER] = profile.disclaimer
            prefs[Keys.SHOW_HEADER] = profile.showHeader
            prefs[Keys.SHOW_FOOTER] = profile.showFooter
            prefs[Keys.SHOW_SIGNATURE] = profile.showSignature
            prefs[Keys.REPORT_IN_HINDI] = profile.reportInHindi
            prefs[Keys.LOGO_IMAGE_PATH] = profile.logoImagePath
            prefs[Keys.SIGNATURE_IMAGE_PATH] = profile.signatureImagePath
            prefs[Keys.CUSTOM_RATES_ENCODED] = profile.customRatesEncoded
            prefs[Keys.HEADER_OFFSET_MM] = profile.headerOffsetMm.coerceIn(-12, 45)
        }
    }

    suspend fun setLogoImagePath(path: String) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.LOGO_IMAGE_PATH] = path
        }
    }

    suspend fun setSignatureImagePath(path: String) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.SIGNATURE_IMAGE_PATH] = path
        }
    }

    suspend fun setCustomRatesEncoded(encoded: String) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_RATES_ENCODED] = encoded
        }
    }

    suspend fun setShowHeader(show: Boolean) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.SHOW_HEADER] = show
        }
    }

    suspend fun setShowFooter(show: Boolean) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.SHOW_FOOTER] = show
        }
    }

    suspend fun setShowSignature(show: Boolean) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.SHOW_SIGNATURE] = show
        }
    }

    suspend fun setReportInHindi(hindi: Boolean) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.REPORT_IN_HINDI] = hindi
        }
    }

    suspend fun setHeaderOffsetMm(offsetMm: Int) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.HEADER_OFFSET_MM] = offsetMm.coerceIn(-12, 45)
        }
    }

    suspend fun resetLabProfile() {
        saveLabProfile(LabProfile())
    }

    suspend fun setAutoCalculate(enabled: Boolean) {
        context.labDataStore.edit { prefs ->
            prefs[Keys.AUTO_CALC_ENABLED] = enabled
        }
    }
}
