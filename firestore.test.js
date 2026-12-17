const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tunis_123";
const BOB_UID = "bob_tunis_456";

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

// --- 1. UNAUTHENTICATED ACCESS DENIAL ---

test("Unauthenticated user: denied on profiles, posts, interactions, comments, and stories", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("posts").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("posts").doc("p1").set({
      userId: ALICE_UID,
      authorHandle: "amira.tn",
      authorName: "Amira",
      location: "Sidi Bou Said",
      neighborhoodTag: "Sidi Bou Said",
      caption: "Hello Tunis",
      imagePreset: "sidi_bou_said",
      filterName: "ORIGINAL",
      likesCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("interactions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("comments").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stories").get()
  );
});

// --- 2. USER PROFILE CRUD & RED TEAM CHECKS ---

test("User profile: owner create, partial update, read succeed; list, cross-user, ghost field, and immutable tampering fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create mirrors TunisGramRepository.ensureProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "amira.tunis",
      displayName: "Amira Ben Salem",
      bio: "Capturing Sidi Bou Said blue doors.",
      neighborhood: "Sidi Bou Said",
      avatarPreset: "sidi_bou_said",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner get succeeds; listing /users is strictly denied
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Cross-user read & update fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update mirrors TunisGramRepository.updateProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "amira.medina",
      displayName: "Amira B.",
      bio: "Exploring the Medina souks",
      neighborhood: "Medina",
      avatarPreset: "medina",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "From the future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// --- 3. USER POSTS CRUD, PARTIAL UPDATES & VALIDATION ---

test("User posts: owner create, list, edit, like-count update, delete succeed; invalid preset/filter, extra id key, cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create mirrors TunisGramRepository.createPost (omits null localImagePath & omits @DocumentId id)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_01")
      .set({
        userId: ALICE_UID,
        authorHandle: "amira.tunis",
        authorName: "Amira Ben Salem",
        location: "Café des Délices, Sidi Bou Said",
        neighborhoodTag: "Sidi Bou Said",
        caption: "Golden hour by the Mediterranean #SidiBouSaid",
        imagePreset: "sidi_bou_said",
        filterName: "COBALT",
        likesCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // List subcollection mirrors TunisGramRepository.observeUserPosts
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("posts").get()
  );

  // Edit post action mirrors TunisGramRepository.updatePost
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_01")
      .update({
        caption: "Updated caption #Tunis",
        location: "Belvedere Steps, Sidi Bou Said",
        neighborhoodTag: "Sidi Bou Said",
        filterName: "MEDINA_GOLD",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Update likesCount action mirrors TunisGramRepository.setInteraction
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_01")
      .update({
        likesCount: 1,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject @DocumentId 'id' inside write payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_02")
      .set({
        id: "post_02",
        userId: ALICE_UID,
        authorHandle: "amira.tunis",
        authorName: "Amira",
        location: "Medina",
        neighborhoodTag: "Medina",
        caption: "Extra id key",
        imagePreset: "medina",
        filterName: "ORIGINAL",
        likesCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject invalid filterName enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_03")
      .set({
        userId: ALICE_UID,
        authorHandle: "amira.tunis",
        authorName: "Amira",
        location: "Carthage",
        neighborhoodTag: "Carthage",
        caption: "Bad filter",
        imagePreset: "carthage",
        filterName: "HACKED_FILTER",
        likesCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject cross-user list/get/delete
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("posts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_01")
      .delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("posts")
      .doc("post_01")
      .delete()
  );
});

// --- 4. INTERACTIONS (LIKES & BOOKMARKS) ---

test("Post interactions: owner create, toggle update, list succeed; mismatched postId & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("interactions")
      .doc("tunis_sidi_01")
      .set({
        userId: ALICE_UID,
        postId: "tunis_sidi_01",
        liked: true,
        saved: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("interactions")
      .doc("tunis_sidi_01")
      .update({
        liked: true,
        saved: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("interactions").get()
  );

  // Reject mismatched postId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("interactions")
      .doc("tunis_sidi_01")
      .set({
        userId: ALICE_UID,
        postId: "different_id",
        liked: true,
        saved: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("interactions").get()
  );
});

// --- 5. COMMENTS & STORIES ---

test("Comments and stories: owner create, list, delete succeed; updates and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  // Comment create, list, deny update, allow delete
  const commentRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("comments")
    .doc("c_01");

  await assertSucceeds(
    commentRef.set({
      userId: ALICE_UID,
      postId: "tunis_sidi_01",
      authorHandle: "amira.tunis",
      authorName: "Amira Ben Salem",
      text: "Love Sidi Bou Said at golden hour!",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("comments").get()
  );
  await assertFails(commentRef.update({ text: "Mutated" }));
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("comments").get()
  );
  await assertSucceeds(commentRef.delete());

  // Story create, list, deny update, allow delete
  const storyRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("stories")
    .doc("s_01");

  await assertSucceeds(
    storyRef.set({
      userId: ALICE_UID,
      authorHandle: "amira.tunis",
      location: "La Marsa Corniche",
      caption: "Mint tea by the sea",
      imagePreset: "cafe",
      filterName: "HARISSA",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stories").get()
  );
  await assertFails(storyRef.update({ caption: "Mutated" }));
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stories").get()
  );
  await assertSucceeds(storyRef.delete());
});

// --- 6. ACCOUNT VERIFICATION & SUBSCRIPTION MEMBERSHIP ---

test("Verification membership: owner activate, switch plan, cancel succeed; badge spoofing & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);
  const memRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("membership")
    .doc("verified");

  // Activate MONTHLY verified subscription
  await assertSucceeds(
    memRef.set({
      userId: ALICE_UID,
      plan: "MONTHLY",
      status: "ACTIVE",
      category: "Photographer",
      fullName: "Amira Ben Salem",
      city: "Tunis",
      priceTnd: "19.90 TND/mo",
      verifiedBadge: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Switch to ANNUAL plan
  await assertSucceeds(
    memRef.update({
      plan: "ANNUAL",
      status: "ACTIVE",
      category: "Creator",
      fullName: "Amira Ben Salem",
      city: "Sidi Bou Said",
      priceTnd: "179.00 TND/yr",
      verifiedBadge: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cancel subscription (verifiedBadge becomes false)
  await assertSucceeds(
    memRef.update({
      plan: "FREE",
      status: "CANCELLED",
      priceTnd: "0 TND",
      verifiedBadge: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject badge spoofing: verifiedBadge: true while FREE or CANCELLED
  await assertFails(
    memRef.update({
      plan: "FREE",
      status: "CANCELLED",
      verifiedBadge: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject cross-user read or write
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("membership")
      .doc("verified")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("membership")
      .doc("verified")
      .update({
        plan: "ANNUAL",
        status: "ACTIVE",
        verifiedBadge: true,
        updatedAt: new Date(Date.now() - 200),
      })
  );
});

// --- 7. REELS CRUD & VALIDATION ---

test("Reels: owner create, list, like-count update, delete succeed; invalid duration & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);
  const reelRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("reels")
    .doc("reel_01");

  await assertSucceeds(
    reelRef.set({
      userId: ALICE_UID,
      authorHandle: "amira.tunis",
      authorName: "Amira Ben Salem",
      location: "Avenue Habib Bourguiba, Msaken",
      neighborhoodTag: "Msaken",
      caption: "Golden evening walk in Msaken #Reels #Msaken",
      audioTitle: "Original audio • Oud & Sahel Sunset",
      imagePreset: "cafe",
      isVideo: false,
      filterName: "MEDINA_GOLD",
      durationSec: 15,
      likesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reels").get()
  );

  await assertSucceeds(
    reelRef.update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range duration
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reels")
      .doc("reel_bad")
      .set({
        userId: ALICE_UID,
        authorHandle: "amira.tunis",
        authorName: "Amira",
        location: "Msaken",
        neighborhoodTag: "Msaken",
        caption: "Too long",
        audioTitle: "Track",
        imagePreset: "cafe",
        isVideo: false,
        filterName: "ORIGINAL",
        durationSec: 999,
        likesCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject cross-user read and delete
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reels").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reels")
      .doc("reel_01")
      .delete()
  );

  await assertSucceeds(reelRef.delete());
});

// --- 8. DIRECT MESSAGES CRUD & VALIDATION ---

test("Direct messages: owner create, list, delete succeed; empty text, update, and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);
  const msgRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("messages")
    .doc("msg_01");

  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      recipientHandle: "etoile.sahel",
      recipientName: "Étoile Sportive du Sahel",
      senderHandle: "amira.tunis",
      text: "Forza L'Étoile from Msaken!",
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").get()
  );

  // Reject immutable message mutation
  await assertFails(msgRef.update({ text: "Tampered" }));

  // Reject empty message
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_empty")
      .set({
        userId: ALICE_UID,
        recipientHandle: "etoile.sahel",
        recipientName: "ESS",
        senderHandle: "amira.tunis",
        text: "",
        createdAt: created,
      })
  );

  // Reject cross-user read & delete
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("messages").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_01")
      .delete()
  );

  await assertSucceeds(msgRef.delete());
});



