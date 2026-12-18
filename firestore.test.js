const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hunter_1";
const BOB_UID = "bob_hunter_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    hunterName: "Shadow Arjun",
    email: "arjun@example.com",
    age: 24,
    sex: "MALE",
    heightCm: 175.0,
    currentWeightKg: 74.0,
    targetWeightKg: 70.0,
    experienceLevel: "INTERMEDIATE",
    primaryGoal: "BUILD_MUSCLE_LOSE_FAT",
    activityLevel: "MODERATE",
    gymAvailable: true,
    trainingDaysPerWeek: 4,
    dietaryPreference: "NON_VEGETARIAN",
    preferredUnits: "METRIC",
    bmr: 1715,
    tdee: 2658,
    calorieTarget: 2408,
    proteinTargetG: 137,
    carbTargetG: 295,
    fatTargetG: 67,
    waterTargetMl: 2590,
    totalXp: 150,
    currentStreak: 2,
    bestStreak: 2,
    lastActiveDateKey: "2026-11-28",
    activeTitle: "Awakened Initiate",
    avatarIndex: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write any hunter profile or subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("foodEntries").get());
});

test("Owner can create and partially update profile while preserving createdAt and rejecting ghost keys", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created)));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 250,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp spoofing
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("foodEntries").doc("meal_1").set({
      userId: ALICE_UID,
      syncId: "meal_1",
      dateKey: "2026-11-28",
      foodName: "Masala Dosa",
      quantity: 1,
      servingSize: "1 dosa",
      mealCategory: "Breakfast",
      calories: 325,
      proteinG: 6.5,
      carbsG: 48.0,
      fatG: 11.5,
      aiEstimate: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("foodEntries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("foodEntries").doc("meal_1").delete());
});

test("XP transactions are append-only and reject updates or negative amounts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const txRef = aliceDb.collection("users").doc(ALICE_UID).collection("xpTransactions").doc("workout_2026-11-28");

  await assertSucceeds(
    txRef.set({
      userId: ALICE_UID,
      actionKey: "workout_2026-11-28",
      amount: 50,
      reason: "Completed workout",
      dateKey: "2026-11-28",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Updates forbidden on XP ledger
  await assertFails(txRef.update({ amount: 500, updatedAt: new Date(Date.now() - 500) }));

  // Negative amount rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("xpTransactions").doc("bad_tx").set({
      userId: ALICE_UID,
      actionKey: "bad_tx",
      amount: -50,
      reason: "Penalty",
      dateKey: "2026-11-28",
      createdAt: now,
      updatedAt: now,
    })
  );
});
