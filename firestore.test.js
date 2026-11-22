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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    displayName: "Alice Puzzle",
    email: "alice@example.com",
    walletBalancePkr: 0,
    totalEarningsPkr: 0,
    levelEarningsPkr: 0,
    bonusEarningsPkr: 0,
    totalWithdrawnPkr: 0,
    completedLevels: [],
    highestUnlockedLevel: 1,
    dailyStreak: 0,
    lastDailyRewardDate: "",
    lastDailyBonusDate: "",
    lastBbDrawDate: "",
    bbDrawPoints: 0,
    hintTokens: 3,
    freezeTokens: 2,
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

test("Unauthenticated user cannot read or write user profiles, transactions, or withdrawals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("withdrawals").get()
  );
});

test("Authenticated owner can initialize profile, complete level for Rs 1, claim daily bonus, spin BB Draw, and withdraw", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Action 1: Complete Level 1 (+1 PKR)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      completedLevels: [1],
      highestUnlockedLevel: 2,
      levelEarningsPkr: 1,
      totalEarningsPkr: 1,
      walletBalancePkr: 1,
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Action 2: Claim Daily Bonus (+10 PKR for withdrawal test)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyStreak: 1,
      lastDailyRewardDate: "2026-11-21",
      bonusEarningsPkr: 10,
      totalEarningsPkr: 11,
      walletBalancePkr: 11,
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Action 3: Free BB Draw (non-cash perks only)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastBbDrawDate: "2026-11-21",
      bbDrawPoints: 50,
      hintTokens: 5,
      freezeTokens: 3,
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Action 4: Submit Rs. 10 withdrawal
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalancePkr: 1,
      totalWithdrawnPkr: 10,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_1").set({
      userId: ALICE_UID,
      method: "EASYPAISA",
      accountTitle: "Alice Khan",
      accountNumber: "03001234567",
      amountPkr: 10,
      status: "PENDING",
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "LEVEL_REWARD",
      title: "Completed Level 1",
      amountPkr: 1,
      bbPointsDelta: 0,
      levelNumber: 1,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // List subcollections succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").get()
  );
});

test("Rejects cheating, ghost fields, future timestamps, non-PENDING withdrawal creation, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Reject inflating level reward by +50 PKR in a single level completion
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      completedLevels: [1],
      highestUnlockedLevel: 2,
      levelEarningsPkr: 50,
      totalEarningsPkr: 50,
      walletBalancePkr: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID, created),
      isAdmin: true,
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, new Date(Date.now() + 120000))
    )
  );

  // Reject creating pre-completed withdrawal
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_cheat").set({
      userId: ALICE_UID,
      method: "EASYPAISA",
      accountTitle: "Alice Khan",
      accountNumber: "03001234567",
      amountPkr: 50,
      status: "COMPLETED",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user reads and writes
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("withdrawals").get()
  );
});
