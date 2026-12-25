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

test("Unauthenticated user: denied access to users and leaderboard", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("leaderboard").limit(50).get());
  await assertFails(
    unauth.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      bestScore: 999999,
      totalStars: 100,
      highestLevel: 50,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner cloud save create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      coins: 250,
      totalCoinsEarned: 250,
      highestUnlockedLevel: 1,
      totalStars: 0,
      bestScore: 0,
      hammers: 3,
      bombs: 2,
      extraMovesBoosters: 2,
      shuffles: 3,
      winStreak: 0,
      bestWinStreak: 0,
      totalPops: 0,
      maxCombo: 0,
      avatarHat: "CROWN",
      avatarAccessory: "NONE",
      avatarFrame: "CLASSIC",
      avatarAura: "PINK",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid partial update preserving immutable userId & createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 410,
      highestUnlockedLevel: 4,
      totalStars: 9,
      bestScore: 3800,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ coins: 0 })
  );
  // Listing private users collection blocked
  await assertFails(aliceDb.collection("users").get());
});

test("Global leaderboard: signed-in bounded query allowed, cross-user write and unbounded list denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      bestScore: 4200,
      totalStars: 12,
      highestLevel: 5,
      avatarHat: "CROWN",
      avatarFrame: "GOLD",
      avatarAura: "PINK",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can view Alice's public non-PII entry and query top 50
  await assertSucceeds(bobDb.collection("leaderboard").doc(ALICE_UID).get());
  await assertSucceeds(
    bobDb.collection("leaderboard").orderBy("bestScore", "desc").limit(50).get()
  );

  // Unbounded list query (limit > 50 or omitted) rejected
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({ bestScore: 1 })
  );

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      bestScore: 100,
      totalStars: 1,
      highestLevel: 1,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Out-of-bounds level (> 1000) rejected
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      bestScore: 100,
      totalStars: 1,
      highestLevel: 1001,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Time Attack leaderboard: bounded query allowed, unauth and cross-user denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("timeAttack").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      bestScore: 8450,
      avatarHat: "WIZARD",
      avatarFrame: "RAINBOW",
      avatarAura: "COSMIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("timeAttack").orderBy("bestScore", "desc").limit(50).get()
  );
  await assertFails(unauthDb.collection("timeAttack").limit(50).get());
  await assertFails(bobDb.collection("timeAttack").get());
  await assertFails(
    bobDb.collection("timeAttack").doc(ALICE_UID).update({ bestScore: 1 })
  );
});

test("Weekly leaderboard: bounded query allowed, bad weekKey and cross-user write denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const weekKey = "2026-W52";

  await assertSucceeds(
    aliceDb.collection("weekly").doc(weekKey).collection("entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      weekKey,
      displayName: "Alice",
      bestScore: 12500,
      avatarHat: "CROWN",
      avatarFrame: "GOLD",
      avatarAura: "GOLD",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("weekly").doc(weekKey).collection("entries").orderBy("bestScore", "desc").limit(50).get()
  );
  await assertFails(unauthDb.collection("weekly").doc(weekKey).collection("entries").limit(50).get());
  await assertFails(bobDb.collection("weekly").doc(weekKey).collection("entries").get());
  await assertFails(
    bobDb.collection("weekly").doc(weekKey).collection("entries").doc(ALICE_UID).update({ bestScore: 1 })
  );
  await assertFails(
    aliceDb.collection("weekly").doc("BADKEY").collection("entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      weekKey: "BADKEY",
      displayName: "Alice",
      bestScore: 100,
      createdAt: now,
      updatedAt: now,
    })
  );
});
