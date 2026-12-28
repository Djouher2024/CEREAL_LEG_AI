const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sites").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("trials").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sites").doc("site_1").set({
      userId: ALICE_UID,
      name: "Site test",
      wilaya: "Setif",
      zone: "SEMI_ARIDE",
      latitude: 36.19,
      longitude: 5.41,
      altitudeM: 1000,
      rainfallMm: 410,
      tempAvgC: 15.0,
      soilTexture: "Limono-argileux",
      dataOrigin: "MEASURED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Owner can CRUD AgroSite, reject ghost field, reject cross-user read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sites").doc("site_1").set({
      userId: ALICE_UID,
      name: "Parcelle pilote Setif",
      wilaya: "Setif",
      zone: "SEMI_ARIDE",
      latitude: 36.19,
      longitude: 5.41,
      altitudeM: 1096,
      rainfallMm: 410,
      tempAvgC: 14.2,
      soilTexture: "Limono-argilo-calcaire",
      dataOrigin: "MEASURED",
      sentinelStatus: "Prepare API",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // List own subcollection succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sites").get());

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sites").doc("site_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sites").get());

  // Ghost / @DocumentId field rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sites").doc("site_2").set({
      id: "site_2",
      userId: ALICE_UID,
      name: "Ghost id",
      wilaya: "Setif",
      zone: "SEMI_ARIDE",
      latitude: 36.19,
      longitude: 5.41,
      altitudeM: 1000,
      rainfallMm: 400,
      tempAvgC: 15,
      soilTexture: "Argileux",
      dataOrigin: "MEASURED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sites").doc("site_3").set({
      userId: ALICE_UID,
      name: "Future ts",
      wilaya: "Setif",
      zone: "SEMI_ARIDE",
      latitude: 36.19,
      longitude: 5.41,
      altitudeM: 1000,
      rainfallMm: 400,
      tempAvgC: 15,
      soilTexture: "Argileux",
      dataOrigin: "MEASURED",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("ExperimentalTrial create & validationStatus partial update match Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(10000);
  const trialRef = aliceDb.collection("users").doc(ALICE_UID).collection("trials").doc("trial_1");

  await assertSucceeds(
    trialRef.set({
      userId: ALICE_UID,
      siteId: "site_1",
      siteName: "Setif Pilote",
      zone: "SEMI_ARIDE",
      campaign: "2025/2026",
      plotCode: "P1",
      blockName: "B1",
      replication: 1,
      systemType: "CEREALE_LEGUMINEUSE",
      cropSpecies: "Ble dur",
      variety: "Waha",
      dataOrigin: "MEASURED",
      validationStatus: "A_VALIDER",
      yieldQha: 24.5,
      biomassTMsHa: 5.8,
      nAppliedKgHa: 70,
      pAppliedKgHa: 45,
      kAppliedKgHa: 30,
      irrigationMm: 0,
      residuesTMsHa: 2.1,
      soilPhBefore: 7.8,
      soilPhAfter: 7.7,
      organicMatterBefore: 1.25,
      organicMatterAfter: 1.38,
      organicCarbonBefore: 0.72,
      organicCarbonAfter: 0.80,
      totalNBefore: 0.09,
      totalNAfter: 0.10,
      availNBefore: 24,
      availNAfter: 28,
      phosphorusPpm: 18,
      potassiumPpm: 210,
      salinityDsM: 0.8,
      bulkDensity: 1.32,
      bioActivityIndex: 58,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    trialRef.update({
      validationStatus: "VALIDE",
      updatedAt: pastDate(1000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    trialRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
});

test("CropRotation, NitrogenRecord, Workshop, Participant, OIAC, Deliverable & DssLog succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(10000);
  const base = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    base.collection("rotations").doc("rot_1").set({
      userId: ALICE_UID,
      name: "Ble-PoisChiche-Orge",
      zone: "SEMI_ARIDE",
      systemType: "CEREALE_LEGUMINEUSE",
      years: 3,
      crops: ["Ble dur", "Pois chiche", "Orge"],
      dataOrigin: "ESTIMATED",
      validationStatus: "A_VALIDER",
      productivityScore: 71,
      uncertaintyPct: 22,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("nitrogen_records").doc("n_1").set({
      userId: ALICE_UID,
      zone: "SEMI_ARIDE",
      siteName: "Setif",
      campaign: "2025/2026",
      systemType: "CEREALE_LEGUMINEUSE",
      refNitrogenKgHa: 100,
      optNitrogenKgHa: 75,
      refYieldQha: 25,
      optYieldQha: 24.8,
      nUptakeKgHa: 55,
      dataOrigin: "MEASURED",
      validationStatus: "A_VALIDER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("workshops").doc("ws_1").set({
      userId: ALICE_UID,
      title: "Atelier Setif",
      dateStr: "2026-04-15",
      wilaya: "Setif",
      zone: "SEMI_ARIDE",
      theme: "Rotations",
      trainer: "Equipe PNR",
      status: "PLANIFIE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("participants").doc("p_1").set({
      userId: ALICE_UID,
      workshopId: "ws_1",
      fullName: "Ahmed Benali",
      roleType: "AGRICULTEUR",
      organization: "Exploitation",
      attended: true,
      assessmentScore: 16.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("oiac_activities").doc("oiac_1").set({
      userId: ALICE_UID,
      title: "Journee demo OIAC",
      activityType: "Demonstration",
      dateStr: "2026-05-01",
      partnerUnit: "OIAC",
      status: "EN_COURS",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("deliverables").doc("L1").set({
      userId: ALICE_UID,
      code: "L1",
      title: "Essais pluriannuels",
      targetYear: 1,
      status: "EN_COURS",
      progressPct: 15,
      objective: "Installer essais",
      kpiSummary: "4 zones",
      activitiesDone: "Architecture",
      resultsObtained: "En attente",
      evidenceNotes: "Protocoles",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    base.collection("dss_logs").doc("dss_1").set({
      userId: ALICE_UID,
      scenarioTitle: "Semi-aride • Cereale-Leg",
      zone: "SEMI_ARIDE",
      rotationName: "Ble dur -> Pois chiche -> Orge",
      modelUsed: "gemini-4-carbon (HIGH)",
      validationQuality: "Exploratoire",
      uncertaintySummary: "Elevee",
      dataUsedSummary: "0 essai mesure",
      recommendationText: "Validation requise",
      limitsText: "Ne remplace pas un essai terrain",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
