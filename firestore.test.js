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

function pastDate(offsetMs = 1000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user cannot read or write profiles, streaks, or history", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("streaks").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("streaks")
      .doc("streak_1")
      .set({
        userId: ALICE_UID,
        title: "Study Focus",
        colorKey: "BLUE",
        iconKey: "BOOK",
        startedAtMillis: Date.now() - 10000,
        milestoneDays: 30,
        bestDurationMillis: 0,
        restartCount: 0,
        featured: true,
        createdAt: pastDate(2000),
        updatedAt: pastDate(2000),
      })
  );
});

test("Owner can create and update UserProfile; ghost fields and immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  const created = pastDate(5000);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      seededDefaults: true,
      showSeconds: true,
      defaultMilestoneDays: 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    profileRef.update({
      showSeconds: false,
      defaultMilestoneDays: 21,
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    profileRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
});

test("Owner can create, list, restart-update, feature-update, and delete streaks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const streaksCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("streaks");
  const created = pastDate(10000);
  const nowMillis = Date.now();

  await assertSucceeds(
    streaksCol.doc("streak_1").set({
      userId: ALICE_UID,
      title: "Study Focus",
      colorKey: "BLUE",
      iconKey: "BOOK",
      startedAtMillis: nowMillis - 86400000,
      milestoneDays: 30,
      bestDurationMillis: 0,
      restartCount: 0,
      featured: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(streaksCol.get());

  // Restart update
  await assertSucceeds(
    streaksCol.doc("streak_1").update({
      startedAtMillis: nowMillis,
      bestDurationMillis: 86400000,
      restartCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Feature toggle update
  await assertSucceeds(
    streaksCol.doc("streak_1").update({
      featured: false,
      updatedAt: pastDate(1000),
    })
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    streaksCol.doc("streak_2").set({
      id: "streak_2",
      userId: ALICE_UID,
      title: "Fitness",
      colorKey: "GREEN",
      iconKey: "FITNESS",
      startedAtMillis: nowMillis,
      milestoneDays: 30,
      bestDurationMillis: 0,
      restartCount: 0,
      featured: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid colorKey or future timestamp
  await assertFails(
    streaksCol.doc("streak_3").set({
      userId: ALICE_UID,
      title: "Bad Color",
      colorKey: "BLACK",
      iconKey: "STAR",
      startedAtMillis: nowMillis,
      milestoneDays: 30,
      bestDurationMillis: 0,
      restartCount: 0,
      featured: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    streaksCol.doc("streak_4").set({
      userId: ALICE_UID,
      title: "Future Timestamp",
      colorKey: "PINK",
      iconKey: "STAR",
      startedAtMillis: nowMillis,
      milestoneDays: 30,
      bestDurationMillis: 0,
      restartCount: 0,
      featured: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  await assertSucceeds(streaksCol.doc("streak_1").delete());
});

test("Owner can create and list immutable history entries with optional note", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const historyCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("history");
  const start = Date.now() - 86400000 * 24;
  const end = Date.now();

  await assertSucceeds(
    historyCol.doc("hist_1").set({
      userId: ALICE_UID,
      streakId: "streak_1",
      streakTitle: "Study Focus",
      colorKey: "BLUE",
      iconKey: "BOOK",
      durationMillis: end - start,
      daysAchieved: 24,
      startedAtMillis: start,
      endedAtMillis: end,
      note: "Reset after exam week",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    historyCol.doc("hist_2").set({
      userId: ALICE_UID,
      streakId: "streak_1",
      streakTitle: "Study Focus",
      colorKey: "BLUE",
      iconKey: "BOOK",
      durationMillis: 3600000,
      daysAchieved: 0,
      startedAtMillis: start,
      endedAtMillis: start + 3600000,
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(historyCol.get());

  // History entries are immutable
  await assertFails(
    historyCol.doc("hist_1").update({
      daysAchieved: 99,
    })
  );
});

test("Cross-user isolation blocks Bob from Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("streaks")
      .doc("alice_streak")
      .set({
        userId: ALICE_UID,
        title: "Alice Streak",
        colorKey: "YELLOW",
        iconKey: "STAR",
        startedAtMillis: Date.now() - 5000,
        milestoneDays: 30,
        bestDurationMillis: 0,
        restartCount: 0,
        featured: true,
        createdAt: pastDate(5000),
        updatedAt: pastDate(5000),
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("streaks").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("streaks")
      .doc("alice_streak")
      .delete()
  );
});
