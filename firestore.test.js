const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_striker_01";
const BOB_UID = "bob_rival_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Striker",
    diamonds: 50,
    lifetimeDiamondsEarned: 50,
    matchesPlayed: 0,
    matchesWon: 0,
    totalEliminations: 0,
    cratesLooted: 0,
    loginStreak: 0,
    lastLoginDate: "",
    equippedSkinId: "skin_recruit",
    equippedAvatarId: "avatar_rookie",
    ownedSkins: ["skin_recruit"],
    ownedAvatars: ["avatar_rookie"],
    claimedAchievements: [],
    boostDoubleDiamonds: 0,
    boostTitaniumVest: 0,
    boostRadarPulse: 0,
    boostRapidReload: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read or write profiles, ledger, or match history", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("diamond_ledger").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("match_history").get()
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's profile and subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("diamond_ledger")
      .doc("tx1")
      .set({
        userId: ALICE_UID,
        title: "Welcome Recruit Drop",
        source: "DAILY_LOGIN",
        amount: 50,
        createdAt: new Date(Date.now() - 2000),
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      diamonds: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("diamond_ledger").get()
  );
});

test("Owner can create profile, claim daily login, record match, spend diamonds in shop, and equip items", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // 1. Create initial profile (Kotlin ensureProfileExists)
  await assertSucceeds(userRef.set(validProfilePayload(ALICE_UID)));

  // 2. Claim daily login reward
  await assertSucceeds(
    userRef.update({
      diamonds: 65,
      lifetimeDiamondsEarned: 65,
      loginStreak: 1,
      lastLoginDate: "2026-12-12",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 3. Record match victory (+58 diamonds)
  await assertSucceeds(
    userRef.update({
      diamonds: 123,
      lifetimeDiamondsEarned: 123,
      matchesPlayed: 1,
      matchesWon: 1,
      totalEliminations: 2,
      cratesLooted: 1,
      boostDoubleDiamonds: 0,
      boostTitaniumVest: 0,
      boostRadarPulse: 0,
      boostRapidReload: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 4. Purchase Inferno Striker skin (80 diamonds)
  await assertSucceeds(
    userRef.update({
      diamonds: 43,
      ownedSkins: ["skin_recruit", "skin_inferno"],
      equippedSkinId: "skin_inferno",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 5. Claim achievement
  await assertSucceeds(
    userRef.update({
      diamonds: 63,
      lifetimeDiamondsEarned: 143,
      claimedAchievements: ["first_drop"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 6. Equip owned skin
  await assertSucceeds(
    userRef.update({
      equippedSkinId: "skin_recruit",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 7. Create diamond ledger and match history entries & list them
  await assertSucceeds(
    userRef.collection("diamond_ledger").doc("tx_win").set({
      userId: ALICE_UID,
      title: "Blaze Victory (#1) • 2 Elims",
      source: "MATCH_REWARD",
      amount: 58,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    userRef.collection("match_history").doc("m_1").set({
      userId: ALICE_UID,
      placement: 1,
      totalPlayers: 12,
      eliminations: 2,
      cratesLooted: 1,
      diamondsEarned: 58,
      survivalSeconds: 74,
      skinUsed: "skin_recruit",
      victory: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(userRef.collection("diamond_ledger").get());
  await assertSucceeds(userRef.collection("match_history").get());
});

test("Security rules reject ghost fields, negative diamonds, unowned equips, future timestamps, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(userRef.set(validProfilePayload(ALICE_UID)));

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc("ghost_doc").set(
      validProfilePayload(ALICE_UID, { isAdmin: true })
    )
  );

  // Reject @DocumentId `id` field inside body
  await assertFails(
    aliceDb.collection("users").doc("id_doc").set(
      validProfilePayload(ALICE_UID, { id: "id_doc" })
    )
  );

  // Reject negative diamonds
  await assertFails(
    userRef.update({
      diamonds: -10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject equipping an unowned skin without paying
  await assertFails(
    userRef.update({
      equippedSkinId: "skin_solar_vanguard",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject arbitrary diamond inflation without matching action
  await assertFails(
    userRef.update({
      diamonds: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    userRef.update({
      displayName: "FutureBot",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    userRef.update({
      displayName: "NewName",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject profile deletion
  await assertFails(userRef.delete());
});
