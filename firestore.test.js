const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_EMAIL = "newlitetechnology02@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, code) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    greenMobId: "GM-" + uid.slice(0, 8).toUpperCase(),
    displayName: "Alice Tester",
    email: "alice@example.com",
    coinBalance: 0,
    totalEarnedCoins: 0,
    tasksCompleted: 0,
    withdrawalsCompleted: 0,
    dailyStreakDay: 0,
    lastCheckInDate: "",
    dailyVideosWatched: 0,
    lastVideoDate: "",
    referralCode: code,
    referredByCode: "",
    referredFriendsCount: 0,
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

test("Unauthenticated access is denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("withdrawal_requests").get());
  await assertFails(unauthDb.collection("referral_codes").doc("GMALICE1").get());
  await assertFails(unauthDb.collection("counters").doc("withdrawals").get());
});

test("User profile creation enforces zero starting balance and rejects self-inflation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "GMALICE1"))
  );

  // Reject starting with hacked balance
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const hacked = validUserPayload(BOB_UID, "GMBOB123");
  hacked.coinBalance = 99999;
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(hacked));

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Task updates respect bounds and reject hacked coin jumps or >50 videos", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "GMALICE1"))
  );

  // Valid video reward update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 5.0,
      totalEarnedCoins: 5.0,
      tasksCompleted: 1,
      dailyVideosWatched: 1,
      lastVideoDate: "2026-12-15",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject >50 videos watched
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 10.0,
      totalEarnedCoins: 10.0,
      tasksCompleted: 2,
      dailyVideosWatched: 51,
      lastVideoDate: "2026-12-15",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject hacked balance jump >250 in single write
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 5000.0,
      totalEarnedCoins: 5000.0,
      tasksCompleted: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Referral code lookup and 1-day 1.5x friend bonus creation enforce anti-self-referral", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const expires = new Date(Date.now() + 24 * 60 * 60 * 1000);

  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("GMALICE1").set({
      code: "GMALICE1",
      ownerUid: ALICE_UID,
      ownerName: "Alice",
      createdAt: now,
    })
  );

  // List query on referral_codes must be denied
  await assertFails(bobDb.collection("referral_codes").get());

  // Bob looks up Alice's code and grants Alice a 1-day 1.5x bonus
  await assertSucceeds(bobDb.collection("referral_codes").doc("GMALICE1").get());
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("referral_bonuses").doc(BOB_UID).set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredName: "Bob",
      multiplier: 1.5,
      expiresAt: expires,
      createdAt: now,
    })
  );

  // Self-referral denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("referral_bonuses").doc(ALICE_UID).set({
      referrerUid: ALICE_UID,
      referredUid: ALICE_UID,
      referredName: "Alice",
      multiplier: 1.5,
      expiresAt: expires,
      createdAt: now,
    })
  );
});

test("Withdrawal request serial counter and owner-scoped queries work; unfiltered queries fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(ALICE_UID).set({
      ...validUserPayload(ALICE_UID, "GMALICE1"),
      coinBalance: 5000,
      totalEarnedCoins: 5000,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Atomic batch: increment counter, deduct balance, create withdrawal request
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("counters").doc("withdrawals"), {
    nextSerial: 2,
    updatedAt: now,
  });
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    coinBalance: 2856,
    withdrawalsCompleted: 1,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("withdrawal_requests").doc("WD-000001"), {
    serialNumber: 1,
    userId: ALICE_UID,
    greenMobId: "GM-ALICE_UI",
    userEmail: "alice@example.com",
    category: "GIFT_CARD",
    provider: "Amazon",
    tierLabel: "Rs 100 Gift Card",
    coinsCost: 2144,
    rupeeValue: 100,
    recipientTarget: "alice@example.com",
    secondaryTarget: "",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("withdrawal_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("withdrawal_requests").get());

  // Bob cannot read Alice's withdrawal request
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("withdrawal_requests").doc("WD-000001").get());

  // Unverified admin email spoof fails
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("withdrawal_requests").doc("WD-000001").get());

  // Verified admin can update status to COMPLETED, then terminal lock prevents further edits
  const realAdminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    realAdminDb.collection("withdrawal_requests").doc("WD-000001").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    realAdminDb.collection("withdrawal_requests").doc("WD-000001").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});
