const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_athlete_1";
const BOB_UID = "bob_athlete_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    displayName: "آرش ورزشکار",
    avatarId: "hero_1",
    gender: "MALE",
    birthYear: 1378,
    birthMonth: 6,
    birthDay: 15,
    heightCm: 180,
    weightKg: 78.5,
    goal: "BULK",
    coins: 120,
    hearts: 5,
    coffeeEnergy: 10,
    xp: 450,
    level: 2,
    streakDays: 4,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("meals").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("attendance").get());
});

test("Owner can create, read, and partially update profile; shadow fields and createdAt mutation rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 200,
      xp: 600,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access is strictly blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, now)));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workouts").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ coins: 9999, updatedAt: now }));
});

test("Workouts, meals, and attendance subcollections mirror Kotlin payloads and reject invalid fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Workout create (no @DocumentId `id` field) & partial toggle
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_1").set({
      userId: ALICE_UID,
      title: "برنامه سینه و پشت بازو",
      sourceType: "PDF",
      dayLabel: "شنبه - روز ۱",
      exercisesSummary: "پرس سینه هالتر ۴x۱۰ | قفسه دمبل ۳x۱۲",
      totalSets: 14,
      estimatedMinutes: 55,
      caloriesBurned: 380,
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_1").update({
      completed: true,
      completedDateJalali: "1405/09/20",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get());

  // Reject extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_bad").set({
      id: "w_bad",
      userId: ALICE_UID,
      title: "Bad",
      sourceType: "PDF",
      dayLabel: "Day 1",
      exercisesSummary: "Squat",
      totalSets: 5,
      estimatedMinutes: 30,
      caloriesBurned: 200,
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Meal log create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("m_1").set({
      userId: ALICE_UID,
      title: "سینه مرغ گریل با برنج قهوه‌ای",
      mealType: "LUNCH",
      calories: 520,
      proteinGrams: 46,
      carbsGrams: 54,
      fatGrams: 11,
      dateKey: "1405-09-20",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("meals").get());

  // Attendance log create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("1405-09-20").set({
      userId: ALICE_UID,
      dateKey: "1405-09-20",
      jalaliDate: "1405/09/20",
      durationMinutes: 65,
      caloriesBurned: 460,
      stepsCount: 7400,
      syncedSource: "SENSOR",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("attendance").get());
});
