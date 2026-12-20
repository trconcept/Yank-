const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_explorer_1";
const BOB_UID = "bob_explorer_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCreatePayload(uid, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Gezgin",
    level: 1,
    xp: 0,
    gold: 250,
    echoEnergy: 20,
    blueShards: 0,
    amberShards: 0,
    chests: 1,
    runeStones: 0,
    powerLevel: 1,
    rangeLevel: 1,
    speedLevel: 1,
    luckLevel: 1,
    currentWorldId: "forest",
    unlockedWorlds: ["forest"],
    totalEchoes: 0,
    totalDiscoveries: 0,
    chestsOpened: 0,
    forestDiscovered: 0,
    crystalDiscovered: 0,
    cityDiscovered: 0,
    infiniteDiscovered: 0,
    claimedAchievements: [],
    pendingIdleEnergy: 0,
    lastActiveEpochMs: Date.now() - 5000,
    boostExpiresEpochMs: 0,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write player saves", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID))
  );
});

test("Owner can create and partially update valid PlayerProgress save", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = validCreatePayload(ALICE_UID);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(payload));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update mirroring GameRepository.saveProgress()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: 540,
      echoEnergy: 48,
      powerLevel: 2,
      totalEchoes: 12,
      totalDiscoveries: 5,
      forestDiscovered: 5,
      xp: 120,
      level: 2,
      claimedAchievements: ["first_echo"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user read, write, list, and delete are strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validCreatePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      gold: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});

test("Rejects ghost field, @DocumentId id field, immutable mutation, invalid enum, and future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Ghost field rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validCreatePayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // @DocumentId `id` field must NOT be persisted in body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validCreatePayload(ALICE_UID),
      id: ALICE_UID,
    })
  );

  // Invalid world enum rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validCreatePayload(ALICE_UID),
      currentWorldId: "volcano",
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validCreatePayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Create valid doc, then test immutable createdAt & ghost field update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cheated: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
