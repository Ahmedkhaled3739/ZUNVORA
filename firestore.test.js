import { createRequire } from "node:module";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const OWNER_UID = "owner_789";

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

test("Unauthenticated user: cannot read or write users, usernames, broadcasts, or rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("usernames").doc("h_testname").get());
  await assertFails(unauthDb.collection("broadcasts").get());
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

test("Usernames: unique handle per player, disallow list scraping, and block Zunvora for non-owners", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const spoofOwnerDb = testEnv.authenticatedContext("spoof_uid", {
    email: "ahmedkhaled976324@gmail.com",
    email_verified: false,
  }).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "ahmedkhaled976324@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice claims unique handle "Champion"
  await assertSucceeds(
    aliceDb.collection("usernames").doc("h_champion").set({
      uid: ALICE_UID,
      displayName: "Champion",
      normalizedName: "champion",
      updatedAt: now,
    })
  );

  // Bob CANNOT overwrite Alice's claimed handle
  await assertFails(
    bobDb.collection("usernames").doc("h_champion").set({
      uid: BOB_UID,
      displayName: "Champion",
      normalizedName: "champion",
      updatedAt: now,
    })
  );

  // Bob CANNOT list/scrape all usernames
  await assertFails(bobDb.collection("usernames").get());

  // Non-owners & unverified email spoofers CANNOT claim "Zunvora" / "zunvora"
  await assertFails(
    aliceDb.collection("usernames").doc("h_zunvora").set({
      uid: ALICE_UID,
      displayName: "Zunvora",
      normalizedName: "zunvora",
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      playerCode: "222333",
      displayName: "Z_u_n_v_o_r_a",
      xp: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      totalMatches: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    spoofOwnerDb.collection("usernames").doc("h_zunvora").set({
      uid: "spoof_uid",
      displayName: "Zunvora",
      normalizedName: "zunvora",
      updatedAt: now,
    })
  );

  // Verified Owner CAN claim "Zunvora"
  await assertSucceeds(
    ownerDb.collection("usernames").doc("h_zunvora").set({
      uid: OWNER_UID,
      displayName: "Zunvora",
      normalizedName: "zunvora",
      updatedAt: now,
    })
  );
});

test("Broadcasts: only verified owner can publish announcements, signed-in users can read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofOwnerDb = testEnv.authenticatedContext("spoof_uid", {
    email: "ahmedkhaled976324@gmail.com",
    email_verified: false,
  }).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "ahmedff5262@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  // Regular user & unverified spoof CANNOT create broadcast
  await assertFails(
    aliceDb.collection("broadcasts").doc("b_1").set({
      title: "Hack",
      body: "Unauthorized",
      targetScope: "all_accounts",
      senderUid: ALICE_UID,
      createdAt: now,
    })
  );
  await assertFails(
    spoofOwnerDb.collection("broadcasts").doc("b_1").set({
      title: "Spoof",
      body: "Unverified",
      targetScope: "all_accounts",
      senderUid: "spoof_uid",
      createdAt: now,
    })
  );

  // Verified owner CAN publish broadcast
  await assertSucceeds(
    ownerDb.collection("broadcasts").doc("b_1").set({
      title: "تحديث جديد",
      body: "ألعاب جديدة متاحة الآن!",
      link: "https://zunvora.pages.dev/",
      targetScope: "all_accounts",
      senderUid: OWNER_UID,
      createdAt: now,
    })
  );

  // Signed-in users CAN read broadcasts (matching client orderBy + limit)
  await assertSucceeds(
    aliceDb.collection("broadcasts").orderBy("createdAt", "desc").limit(3).get()
  );

  // Regular user CANNOT delete owner's broadcast
  await assertFails(aliceDb.collection("broadcasts").doc("b_1").delete());
});

test("User profile & history: owner create, partial displayName + handleId update, cross-user denial", async () => {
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

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      handleId: "h_alice_pro",
      customNameSet: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").get()
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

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

  await assertSucceeds(
    bobDb.collection("rooms").doc("234567").update({
      playerUids: [ALICE_UID, BOB_UID],
      playerNames: ["Alice", "Bob"],
      status: "playing",
      updatedAt: new Date(Date.now() - 5000),
    })
  );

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

  await assertFails(aliceDb.collection("rooms").get());
  await assertSucceeds(
    aliceDb
      .collection("rooms")
      .where("playerUids", "array-contains", ALICE_UID)
      .get()
  );
});
