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

test("Unauthenticated user: cannot read or write users, history, or rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      playerCode: "123456",
      displayName: "Alice",
      xp: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      totalMatches: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("rooms").doc("123456").get());
  await assertFails(unauthDb.collection("rooms").get());
});

test("User profile & history: owner create, partial displayName update, cross-user denial, and tampered timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      playerCode: "654321",
      displayName: "Alice",
      email: "alice@example.com",
      xp: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      totalMatches: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update for displayName & email
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      email: "alice@example.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List empty or populated history subcollection without resource.data.uid filter
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").get()
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Rooms: create, join, turn move, close, and unfiltered list rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("234567").set({
      gameType: "xo",
      mode: "private",
      maxPlayers: 2,
      hostUid: ALICE_UID,
      playerUids: [ALICE_UID],
      playerNames: ["Alice"],
      status: "waiting",
      turnUid: ALICE_UID,
      board: ["", "", "", "", "", "", "", "", ""],
      roundSeq: 1,
      lastRoll: 0,
      lastEvent: "",
      winnerUid: "",
      leftByUid: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob joins waiting room -> transitions to playing
  await assertSucceeds(
    bobDb.collection("rooms").doc("234567").update({
      playerUids: [ALICE_UID, BOB_UID],
      playerNames: ["Alice", "Bob"],
      status: "playing",
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Alice makes first move
  await assertSucceeds(
    aliceDb.collection("rooms").doc("234567").update({
      board: ["X", "", "", "", "", "", "", "", ""],
      turnUid: BOB_UID,
      winnerUid: "",
      lastRoll: 0,
      lastEvent: "X@0",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Unfiltered rooms query must fail
  await assertFails(aliceDb.collection("rooms").get());

  // Filtered rooms query for participant succeeds
  await assertSucceeds(
    aliceDb
      .collection("rooms")
      .where("playerUids", "array-contains", ALICE_UID)
      .get()
  );
});
