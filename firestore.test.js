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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("prayers").get());
  await assertFails(unauthDb.collection("community_prayers").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p1").set({
      userId: ALICE_UID,
      title: "Morning Prayer",
      content: "Lord guide my steps today.",
      category: "PETITION",
      answered: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile isolation and valid Kotlin-mirrored profile create & update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hannah",
      subscriptionTier: "FREE",
      subscriptionActive: false,
      reminderEnabled: true,
      reminderHour: 7,
      reminderMinute: 0,
      savedWomenIds: ["ruth"],
      bookmarkedDevotionalIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update: upgrade subscription and add bookmark
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionTier: "PREMIUM_ANNUAL",
      subscriptionActive: true,
      savedWomenIds: ["ruth", "esther"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      subscriptionActive: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field & invalid subscriptionTier rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionTier: "LIFETIME_HACK",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Prayer journal CRUD, optional field filtering, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create without optional scriptureRef/answeredNote
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_1").set({
      userId: ALICE_UID,
      title: "Peace for the week",
      content: "Help me walk in quiet trust and patience.",
      category: "PETITION",
      answered: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid list query on user subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayers").get()
  );

  // Valid partial update marking prayer answered with note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_1").update({
      answered: true,
      answeredNote: "Felt deep peace during our family conversation!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_2").set({
      id: "p_2",
      userId: ALICE_UID,
      title: "Leak",
      content: "Should fail",
      category: "GRATITUDE",
      answered: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_3").set({
      userId: ALICE_UID,
      title: "Future",
      content: "Tampered time",
      category: "PRAISE",
      answered: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Bob cannot read, list, update, or delete Alice's prayers
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prayers").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prayers").doc("p_1").delete());
});

test("Community prayer board: aligned query, atomic pray-support, and anti-tamper rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("community_prayers").doc("cp_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      anonymousPost: false,
      category: "STRENGTH",
      requestText: "Praying for courage as I start a new season at work.",
      visibility: "PUBLIC",
      prayerCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Aligned list query succeeds
  await assertSucceeds(
    bobDb.collection("community_prayers").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered list query fails
  await assertFails(bobDb.collection("community_prayers").get());

  // Non-atomic count increment without supporter doc fails
  await assertFails(
    bobDb.collection("community_prayers").doc("cp_1").update({
      prayerCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Atomic WriteBatch: create supporter + prayed marker + increment prayerCount by 1 succeeds
  const batch = bobDb.batch();
  const now = new Date(Date.now() - 500);
  batch.set(
    bobDb.collection("community_prayers").doc("cp_1").collection("supporters").doc(BOB_UID),
    { userId: BOB_UID, createdAt: now }
  );
  batch.set(
    bobDb.collection("users").doc(BOB_UID).collection("prayed_prayers").doc("cp_1"),
    { userId: BOB_UID, prayerId: "cp_1", createdAt: now }
  );
  batch.update(bobDb.collection("community_prayers").doc("cp_1"), {
    prayerCount: 1,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Duplicate pray attempt by Bob fails
  const dupBatch = bobDb.batch();
  dupBatch.update(bobDb.collection("community_prayers").doc("cp_1"), {
    prayerCount: 2,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(dupBatch.commit());

  // Bob cannot edit or delete Alice's community prayer
  await assertFails(
    bobDb.collection("community_prayers").doc("cp_1").update({
      requestText: "Tampered request text",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(bobDb.collection("community_prayers").doc("cp_1").delete());

  // Alice can edit her own text (preserving prayerCount) and delete her own post
  await assertSucceeds(
    aliceDb.collection("community_prayers").doc("cp_1").update({
      requestText: "Updated: Thank you sisters for praying with me this week.",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(aliceDb.collection("community_prayers").doc("cp_1").delete());
});
