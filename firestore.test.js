const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_device_1";
const BOB_UID = "bob_device_2";
const CHARLIE_UID = "charlie_device_3";
const LAB_ID = "LAB-ALICE1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validReportPayload({
  labId = LAB_ID,
  createdByUid = ALICE_UID,
  memberUids = [ALICE_UID],
  createdAt = new Date(Date.now() - 5000),
  updatedAt = new Date(Date.now() - 1000),
} = {}) {
  return {
    labId,
    createdByUid,
    memberUids,
    patientName: "BISHEMBER KUMAR",
    patientNameLower: "bishember kumar",
    age: "32",
    sex: "Male",
    referredBy: "Dr. MANISH KUMAR",
    referredByNormalized: "DR. MANISH KUMAR",
    patientCode: "140/26/MU01",
    receivedOn: "08/12/2026",
    reportedOn: "08/12/2026",
    reportDateIso: "2026-12-08",
    panels: ["CBC", "WIDAL"],
    values: { hb: "13.85", widal_result: "POSITIVE", widal_o: "1:320" },
    abnormalCount: 2,
    createdAt,
    updatedAt,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied on users, labs, and lab_reports", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("labs").doc(LAB_ID).get());
  await assertFails(unauthDb.collection("lab_reports").get());
  await assertFails(
    unauthDb.collection("labs").doc(LAB_ID).set({
      ownerId: ALICE_UID,
      labName: "SERUM GROUP",
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("lab_reports").doc("rep_1").set(validReportPayload())
  );
});

test("UserWorkspace: owner CRUD works; cross-user, ghost fields, and future timestamp rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Lab Admin",
      activeLabId: LAB_ID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Partial update switching activeLabId succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeLabId: "LAB-NEW001",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & immutable createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      activeLabId: "LAB-BOB01",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Shared LabWorkspace: 3-device join via Lab Code, filtered query alignment, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Device 1 creates lab
  await assertSucceeds(
    aliceDb.collection("labs").doc(LAB_ID).set({
      ownerId: ALICE_UID,
      labName: "SERUM GROUP",
      memberUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Device 2 cannot read lab before joining
  await assertFails(bobDb.collection("labs").doc(LAB_ID).get());
  // Unfiltered list on labs fails
  await assertFails(aliceDb.collection("labs").get());
  // Filtered query matches Kotlin repository
  await assertSucceeds(
    aliceDb.collection("labs").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Device 2 joins via Action 2 (adds ONLY own UID)
  await assertSucceeds(
    bobDb.collection("labs").doc(LAB_ID).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(bobDb.collection("labs").doc(LAB_ID).get());

  // Device 3 joins via Action 2
  await assertSucceeds(
    charlieDb.collection("labs").doc(LAB_ID).update({
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(charlieDb.collection("labs").doc(LAB_ID).get());

  // Non-owner cannot rename lab or delete lab
  await assertFails(
    bobDb.collection("labs").doc(LAB_ID).update({
      labName: "Hijacked Lab",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("labs").doc(LAB_ID).delete());
});

test("LabReports: Kotlin create/update/query parity across 3 devices, parent lab check, and negative bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Orphaned report without existing parent lab must fail
  await assertFails(
    aliceDb.collection("lab_reports").doc("orphan_1").set(
      validReportPayload({ labId: "NON_EXISTENT_LAB", memberUids: [ALICE_UID] })
    )
  );

  // Create lab with Device 1 + Device 2 + Device 3
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("labs").doc(LAB_ID).set({
      ownerId: ALICE_UID,
      labName: "SERUM GROUP",
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      createdAt: created,
      updatedAt: created,
    });
  });

  // Device 1 creates report synced to all 3 devices (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("lab_reports").doc("rep_001").set(
      validReportPayload({
        labId: LAB_ID,
        createdByUid: ALICE_UID,
        memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
        createdAt: created,
        updatedAt: created,
      })
    )
  );

  // Device 2 & Device 3 immediately read and query the report via Kotlin repository query
  await assertSucceeds(bobDb.collection("lab_reports").doc("rep_001").get());
  await assertSucceeds(charlieDb.collection("lab_reports").doc("rep_001").get());
  await assertSucceeds(
    bobDb.collection("lab_reports").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Unfiltered list query on lab_reports MUST fail
  await assertFails(aliceDb.collection("lab_reports").get());

  // Partial edit update from Device 2 preserving createdAt/labId/createdByUid succeeds
  await assertSucceeds(
    bobDb.collection("lab_reports").doc("rep_001").update({
      patientName: "BISHEMBER KUMAR SHARMA",
      patientNameLower: "bishember kumar sharma",
      referredBy: "Dr. R.S PANDIT",
      referredByNormalized: "DR. R.S PANDIT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId `id` field inside create payload
  await assertFails(
    aliceDb.collection("lab_reports").doc("rep_bad_id").set({
      id: "rep_bad_id",
      ...validReportPayload({ memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID] }),
    })
  );

  // Reject invalid ISO date format
  await assertFails(
    aliceDb.collection("lab_reports").doc("rep_bad_date").set({
      ...validReportPayload({ memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID] }),
      reportDateIso: "08/12/2026",
    })
  );

  // Reject immutable field modification (createdByUid / createdAt)
  await assertFails(
    bobDb.collection("lab_reports").doc("rep_001").update({
      createdByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Outsider (not in memberUids) cannot read or modify report
  const outsiderDb = testEnv.authenticatedContext("outsider_999").firestore();
  await assertFails(outsiderDb.collection("lab_reports").doc("rep_001").get());
  await assertFails(outsiderDb.collection("lab_reports").doc("rep_001").delete());
});
