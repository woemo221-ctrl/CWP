const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cwp_101";
const BOB_UID = "bob_cwp_202";
const CHARLIE_UID = "charlie_cwp_303";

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

test("Unauthenticated requests are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("pledges").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("pool_teams").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("community_messages").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("private_threads").where("participantUids", "array-contains", ALICE_UID).get());
});

test("Money Pool 30/60/90-Day Run: create, peer check-in boost, and pool_checkins parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("pool_teams").doc("pool_1").set({
      userId: ALICE_UID,
      teamName: "Columbus 30-Day Sprinters",
      captainName: "Alice M.",
      city: "Columbus, OH",
      poolCategory: "30-Day Run",
      runDays: 30,
      goalTitle: "Winter Tires & Brake Fund",
      goalAmountUsd: 450,
      savedAmountUsd: 30,
      streakDays: 1,
      points: 10,
      membersCount: 5,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject invalid runDays (e.g. 45)
  await assertFails(
    aliceDb.collection("pool_teams").doc("pool_bad").set({
      userId: ALICE_UID,
      teamName: "Bad Run",
      captainName: "Alice M.",
      city: "Columbus, OH",
      poolCategory: "30-Day Run",
      runDays: 45,
      goalTitle: "Invalid",
      goalAmountUsd: 300,
      savedAmountUsd: 0,
      streakDays: 0,
      points: 10,
      membersCount: 3,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can contribute a savings boost (+$20, +10 pts, +1 streak)
  await assertSucceeds(
    bobDb.collection("pool_teams").doc("pool_1").update({
      savedAmountUsd: 50,
      points: 20,
      streakDays: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot hijack goalTitle or jump savedAmountUsd by +5000
  await assertFails(
    bobDb.collection("pool_teams").doc("pool_1").update({
      goalTitle: "Hijacked Goal",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("pool_teams").doc("pool_1").update({
      savedAmountUsd: 5000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob logs check-in tied to pool_1
  await assertSucceeds(
    bobDb.collection("pool_checkins").doc("chk_1").set({
      userId: BOB_UID,
      teamId: "pool_1",
      teamName: "Columbus 30-Day Sprinters",
      memberName: "Bob K.",
      amountUsd: 20,
      note: "Day 2 savings drop",
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Checkin referencing non-existent team fails
  await assertFails(
    bobDb.collection("pool_checkins").doc("chk_bad").set({
      userId: BOB_UID,
      teamId: "missing_team",
      teamName: "Ghost",
      memberName: "Bob K.",
      amountUsd: 20,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Community Chat & Member Directory: public non-PII reads, owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("member_directory").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice M.",
      roleTag: "WoeCo Member",
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot overwrite Alice's directory entry
  await assertFails(
    bobDb.collection("member_directory").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Spoofed",
      roleTag: "Admin",
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("community_messages").doc("msg_1").set({
      userId: ALICE_UID,
      senderName: "Alice M.",
      channel: "Money Pools",
      body: "Who is joining the 60-day emergency fund sprint?",
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("community_messages").where("visibility", "==", "public").get()
  );
  // Bob cannot delete Alice's community message
  await assertFails(bobDb.collection("community_messages").doc("msg_1").delete());
});

test("Private 1:1 Direct Chat: strict participantUids isolation across threads and subcollection messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const threadId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("private_threads").doc(threadId).set({
      participantUids: [ALICE_UID, BOB_UID],
      participantLabels: ["Alice M.", "Bob K."],
      createdBy: ALICE_UID,
      lastMessage: "Hey Bob, ready for our 30-day goal run?",
      lastSenderId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("private_threads").doc(threadId).collection("messages").doc("pm_1").set({
      senderId: ALICE_UID,
      senderName: "Alice M.",
      participantUids: [ALICE_UID, BOB_UID],
      body: "Hey Bob, ready for our 30-day goal run?",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob (participant) can query threads & messages
  await assertSucceeds(
    bobDb.collection("private_threads").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("private_threads").doc(threadId).collection("messages")
      .where("participantUids", "array-contains", BOB_UID).get()
  );

  // Bob can reply
  await assertSucceeds(
    bobDb.collection("private_threads").doc(threadId).collection("messages").doc("pm_2").set({
      senderId: BOB_UID,
      senderName: "Bob K.",
      participantUids: [ALICE_UID, BOB_UID],
      body: "Count me in!",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie (outsider) CANNOT read thread, list threads with Alice's UID, or read/write messages
  await assertFails(charlieDb.collection("private_threads").doc(threadId).get());
  await assertFails(
    charlieDb.collection("private_threads").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    charlieDb.collection("private_threads").doc(threadId).collection("messages")
      .where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    charlieDb.collection("private_threads").doc(threadId).collection("messages").doc("pm_hack").set({
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      participantUids: [ALICE_UID, BOB_UID],
      body: "Snooping",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Wish List $100 cap and private PII funnel_leads isolation remain enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("wish_items").doc("wish_1").set({
      userId: ALICE_UID,
      requesterName: "Alice M.",
      itemTitle: "Work Boots",
      category: "Tools & Gear",
      amountUsd: 95,
      visibility: "public",
      status: "entered",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("wish_items").doc("wish_over").set({
      userId: ALICE_UID,
      requesterName: "Alice M.",
      itemTitle: "Over Cap",
      category: "Education",
      amountUsd: 150,
      visibility: "public",
      status: "entered",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("funnel_leads").get());
});

test("Earned Awards: owner can claim valid badge, cross-user access and invalid XP are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("earned_awards").doc("founding_seat").set({
      userId: ALICE_UID,
      awardId: "founding_seat",
      title: "Founding Seat Holder",
      tier: "Bronze",
      xp: 100,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid XP (> 1000) fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("earned_awards").doc("bad_xp").set({
      userId: ALICE_UID,
      awardId: "bad_xp",
      title: "Hack",
      tier: "Diamond",
      xp: 99999,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or write Alice's earned_awards
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("earned_awards").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("earned_awards").doc("pool_captain").set({
      userId: ALICE_UID,
      awardId: "pool_captain",
      title: "Money Pool Captain",
      tier: "Silver",
      xp: 150,
      createdAt: now,
      updatedAt: now,
    })
  );
});

