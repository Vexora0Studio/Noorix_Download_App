const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const ADMIN_UID = "admin_omar_999";
const ADMIN_EMAIL = "omarmotaz.develepor@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

test("Unauthenticated user cannot read or write any Noorix collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("community_posts").where("status", "==", "approved").get());
  await assertFails(unauth.collection("app_config").doc("ai_settings").get());
  await assertFails(
    unauth.collection("community_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      category: "reflection",
      title: "Test",
      body: "Body",
      status: "approved",
      likesCount: 0,
      commentsCount: 0,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile isolation, self-role escalation prevention, and admin read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const ts = pastDate(10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Noor",
      email: "alice@example.com",
      preferredLanguage: "ar",
      role: "user",
      khatmahPct: 25,
      totalXp: 180,
      streakDays: 4,
      activeGoal: "صفحتان يومياً",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice can update her own progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      khatmahPct: 30,
      totalXp: 210,
      updatedAt: pastDate(1000),
    })
  );

  // Alice cannot escalate her role to admin or set banned
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Alice cannot create a profile with pre-set admin role
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      preferredLanguage: "en",
      role: "admin",
      khatmahPct: 0,
      totalXp: 0,
      streakDays: 0,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's PII profile or list /users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Verified admin can list users and read Alice's profile
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).get());
});

test("Email spoofing with email_verified=false is rejected for admin privileges", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofedAdminDb.collection("users").get());
  await assertFails(
    spoofedAdminDb.collection("app_config").doc("ai_settings").set({
      defaultModel: "gemini-3.8-flash",
      maxRequestsPerMinute: 12,
      communityEnabled: true,
      maintenanceMode: false,
      updatedBy: "spoof_uid",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User subcollections (bookmarks, sadaqah, life_logs) enforce strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      kind: "hadith",
      refId: "bukhari_1",
      title: "إنما الأعمال بالنيات",
      snippet: "صحيح البخاري",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sadaqah").doc("sad_1").set({
      userId: ALICE_UID,
      amount: 50,
      currency: "USD",
      category: "كفالة يتيم",
      dateKey: "2026-11-28",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("life_logs").doc("2026-11-28").set({
      userId: ALICE_UID,
      dateKey: "2026-11-28",
      prayersCompletedCount: 5,
      adhkarCompletedCount: 12,
      quranPagesRead: 4,
      fastingObserved: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // List own subcollections works
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sadaqah").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("life_logs").get());

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sadaqah").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").get());
});

test("Community posts: filtered query succeeds, unfiltered list fails for normal users, atomic batch likes enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_101").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      category: "reflection",
      title: "تدبر سورة الفاتحة",
      body: "إياك نعبد وإياك نستعين تذكرنا بالاستعانة بالله في كل أمر.",
      status: "approved",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query matches rule
  await assertSucceeds(
    bobDb.collection("community_posts").where("status", "==", "approved").get()
  );

  // Unfiltered query rejected for regular user
  await assertFails(bobDb.collection("community_posts").get());

  // Non-atomic likesCount increment without creating /likes/{uid} fails
  await assertFails(
    bobDb.collection("community_posts").doc("post_101").update({
      likesCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Atomic batch like succeeds
  const batch = bobDb.batch();
  const postRef = bobDb.collection("community_posts").doc("post_101");
  const likeRef = postRef.collection("likes").doc(BOB_UID);
  batch.set(likeRef, { userId: BOB_UID, createdAt: pastDate(1000) });
  batch.update(postRef, { likesCount: 1, updatedAt: pastDate(1000) });
  await assertSucceeds(batch.commit());

  // Comment create & atomic comment counter
  await assertSucceeds(
    postRef.collection("comments").doc("c_1").set({
      authorId: BOB_UID,
      authorName: "Bob",
      body: "جزاكم الله خيراً",
      status: "approved",
      createdAt: pastDate(900),
      updatedAt: pastDate(900),
    })
  );

  // Moderation: Bob cannot hide Alice's post, Admin can
  await assertFails(
    bobDb.collection("community_posts").doc("post_101").update({
      status: "hidden",
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    adminDb.collection("community_posts").doc("post_101").update({
      status: "hidden",
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp spoofing rejected
  await assertFails(
    aliceDb.collection("community_posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      category: "dua",
      title: "Future spoof",
      body: "Spoof",
      status: "approved",
      likesCount: 0,
      commentsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Admin config, releases, content reports, and immutable audit logs enforce RBAC", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = pastDate(5000);

  // Non-admin cannot modify app_config/ai_settings or app_releases
  await assertFails(
    aliceDb.collection("app_config").doc("ai_settings").set({
      defaultModel: "gemini-3.8-flash",
      maxRequestsPerMinute: 12,
      communityEnabled: true,
      maintenanceMode: false,
      updatedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("app_config").doc("ai_settings").set({
      defaultModel: "gemini-3.8-flash",
      maxRequestsPerMinute: 12,
      communityEnabled: true,
      maintenanceMode: false,
      bannerMessageAr: "مرحباً بكم في نوريكس 4.0",
      bannerMessageEn: "Welcome to Noorix 4.0",
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("app_config").doc("ai_settings").get());

  await assertSucceeds(
    adminDb.collection("app_releases").doc("v4_0").set({
      versionName: "4.0",
      versionCode: 5,
      titleAr: "إصدار 4.0",
      titleEn: "Version 4.0",
      notesAr: "منصة إسلامية ذكية متكاملة",
      notesEn: "Ultimate Islamic digital ecosystem",
      isMandatory: false,
      publishedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("app_releases").get());

  // Audit logs: Alice can append ai_request telemetry, cannot read or delete audit logs
  await assertSucceeds(
    aliceDb.collection("audit_logs").doc("log_1").set({
      actorId: ALICE_UID,
      eventType: "ai_request",
      summary: "gemini-3.8-flash response ok",
      latencyMs: 640,
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("audit_logs").get());
  await assertSucceeds(adminDb.collection("audit_logs").get());
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});

test("Noorix V7: v7_state, ai_conversations owner isolation, and gemini-4-hydrogen / Ramadan admin flags", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = pastDate(5000);

  // Valid v7_state write & update by owner succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("v7_state").doc("quran_progress").set({
      userId: ALICE_UID,
      payloadJson: '{"lastSurah":2,"khatmahPct":15}',
      version: 7,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("v7_state").doc("quran_progress").update({
      payloadJson: '{"lastSurah":3,"khatmahPct":20}',
      version: 7,
      updatedAt: pastDate(1000),
    })
  );

  // Arbitrary stateId rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("v7_state").doc("unknown_slice").set({
      userId: ALICE_UID,
      payloadJson: "{}",
      version: 7,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user read/write on v7_state rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("v7_state").doc("quran_progress").get());

  // AI conversations owner CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_conversations").doc("conv_1").set({
      userId: ALICE_UID,
      title: "Tafsir Ayah al-Kursi",
      messagesJson: '[{"role":"USER","text":"Explain 2:255"}]',
      isFavorite: true,
      modelUsed: "gemini-4-hydrogen",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ai_conversations").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ai_conversations").get());

  // Admin can configure gemini-4-hydrogen and Ramadan banner/toggle
  await assertSucceeds(
    adminDb.collection("app_config").doc("ai_settings").set({
      defaultModel: "gemini-4-hydrogen",
      maxRequestsPerMinute: 12,
      communityEnabled: true,
      maintenanceMode: false,
      ramadanSectionEnabled: true,
      ramadanBannerMessageAr: "رمضان يجمعنا على الخير قريباً",
      ramadanBannerMessageEn: "Ramadan Mubarak experience coming soon",
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("app_config").doc("ai_settings").update({
      ramadanSectionEnabled: false,
      updatedAt: pastDate(500),
    })
  );
});

