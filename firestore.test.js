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

test("Unauthenticated user: denied read/write across all user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("daily_notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("daily_notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Catatan",
      content: "Isi catatan",
      dateKey: "2026-12-10",
      category: "REFLEKSI",
      mood: "TENANG",
      pinned: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("prayer_logs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("hadith_bookmarks").get());
});

test("DailyNote: owner create, partial update, list, and delete succeed; invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const notesRef = aliceDb.collection("users").doc(ALICE_UID).collection("daily_notes");

  // Valid create matching Kotlin DailyNoteRepository (without @DocumentId "id")
  await assertSucceeds(
    notesRef.doc("note_1").set({
      userId: ALICE_UID,
      title: "Muhasabah Subuh",
      content: "Alhamdulillah bangun tepat waktu sebelum subuh dan sempat dzikir pagi.",
      dateKey: "2026-12-10",
      hijriDateLabel: "29 Jumadil Akhir 1448 H",
      category: "REFLEKSI",
      mood: "BERSYUKUR",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List subcollection succeeds
  await assertSucceeds(notesRef.get());

  // Valid partial update preserving createdAt and userId
  await assertSucceeds(
    notesRef.doc("note_1").update({
      title: "Muhasabah Subuh & Dhuha",
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    notesRef.doc("note_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra @DocumentId "id" field on create
  await assertFails(
    notesRef.doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      title: "Invalid ID Field",
      content: "Tidak boleh ada field id",
      dateKey: "2026-12-10",
      category: "IBADAH",
      mood: "TENANG",
      pinned: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid enum category or future timestamp
  await assertFails(
    notesRef.doc("note_3").set({
      userId: ALICE_UID,
      title: "Bad Category",
      content: "Test",
      dateKey: "2026-12-10",
      category: "UNKNOWN_CAT",
      mood: "TENANG",
      pinned: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  await assertSucceeds(notesRef.doc("note_1").delete());
});

test("Cross-user isolation: Bob cannot read or write Alice's notes, prayer logs, or bookmarks", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("daily_notes").doc("alice_note").set({
      userId: ALICE_UID,
      title: "Catatan Pribadi",
      content: "Rahasia muhasabah",
      dateKey: "2026-12-10",
      category: "DOA",
      mood: "HARAP",
      pinned: false,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
    await db.collection("users").doc(ALICE_UID).collection("prayer_logs").doc("2026-12-10").set({
      userId: ALICE_UID,
      dateKey: "2026-12-10",
      subuhDone: true,
      dzuhurDone: true,
      asharDone: false,
      maghribDone: false,
      isyaDone: false,
      dzikirPagiDone: true,
      dzikirSoreDone: false,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("daily_notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("daily_notes").doc("alice_note").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("daily_notes").doc("alice_note").update({ title: "Hijack" })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prayer_logs").doc("2026-12-10").get());
});

test("PrayerLog & HadithBookmark: owner create and update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const logRef = aliceDb.collection("users").doc(ALICE_UID).collection("prayer_logs").doc("2026-12-10");
  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-10",
      subuhDone: true,
      dzuhurDone: false,
      asharDone: false,
      maghribDone: false,
      isyaDone: false,
      dzikirPagiDone: true,
      dzikirSoreDone: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    logRef.update({
      dzuhurDone: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const bookmarkRef = aliceDb.collection("users").doc(ALICE_UID).collection("hadith_bookmarks").doc("hadith_01");
  await assertSucceeds(
    bookmarkRef.set({
      userId: ALICE_UID,
      hadithId: "hadith_01",
      title: "Niat dalam Beramal",
      narrator: "HR. Bukhari & Muslim",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(bookmarkRef.delete());
});
