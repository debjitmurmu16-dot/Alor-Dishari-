const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";
const TEACHER_UID = "teacher_bhajahari_001";
const ADMIN_EMAIL = "creatwithdeb08@gmail.com";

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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users cannot read or write any protected collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("courses").get());
  await assertFails(unauthDb.collection("enrollments").get());
  await assertFails(unauthDb.collection("payment_submissions").get());
  await assertFails(unauthDb.collection("certificates").get());
  await assertFails(unauthDb.collection("study_materials").get());
  await assertFails(unauthDb.collection("test_attempts").get());
});

test("User profile: self-create, partial update, cross-user PII denial, and anti-role-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(5000);

  // Valid student self-registration
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentCode: "AD-2026-ALICE",
      fullName: "Alice Mondal",
      email: "alice@example.com",
      phone: "9876543210",
      guardianName: "Ramesh Mondal",
      studentClass: "Class X",
      role: "STUDENT",
      accountStatus: "PENDING",
      preferredLanguage: "BILINGUAL",
      attendanceCount: 0,
      studyStreakDays: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject self-assignment to SUPER_ADMIN or TEACHER
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      studentCode: "AD-2026-BOB",
      fullName: "Bob Fake",
      email: "bob@example.com",
      phone: "9876543211",
      guardianName: "Parent",
      studentClass: "Class X",
      role: "SUPER_ADMIN",
      accountStatus: "APPROVED",
      preferredLanguage: "EN",
      attendanceCount: 0,
      studyStreakDays: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      studentCode: "AD-2026-BOB",
      fullName: "Bob",
      email: "bob@example.com",
      phone: "9876543211",
      guardianName: "Parent",
      studentClass: "Class X",
      role: "STUDENT",
      accountStatus: "PENDING",
      preferredLanguage: "EN",
      attendanceCount: 0,
      studyStreakDays: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student can update allowed profile fields only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "BN",
      studyStreakDays: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot approve own account or change role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "APPROVED",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read/list must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofedDb = testEnv.authenticatedContext("attacker_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofedDb.collection("users").get());
  await assertFails(
    spoofedDb.collection("notices").doc("notice_1").set({
      title: "Fake Notice",
      titleBn: "",
      body: "Spoofed",
      bodyBn: "",
      category: "GENERAL",
      published: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Enrollments & UPI Payments: student submission, owner-filtered list, teacher verification, anti-tamper", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("teachers").doc(TEACHER_UID).set({
      uid: TEACHER_UID,
      email: "teacher@alordishari.in",
      displayName: "Bhajahari Gorai",
      roleLabel: "TEACHER",
      createdAt: pastDate(10000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const ts = pastDate(5000);

  // Alice creates a PENDING enrollment
  await assertSucceeds(
    aliceDb.collection("enrollments").doc(`${ALICE_UID}_class_x_2027_28`).set({
      userId: ALICE_UID,
      studentName: "Alice Mondal",
      studentCode: "AD-2026-ALICE",
      courseId: "class_x_2027_28",
      courseTitle: "Class X Madhyamik (2027-28)",
      session: "2027-28",
      feeAmount: 4900,
      status: "PENDING",
      masterCourseEligible: false,
      completionPercent: 0,
      teacherApprovedCompletion: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice submits a PENDING UPI payment
  await assertSucceeds(
    aliceDb.collection("payment_submissions").doc("pay_alice_1").set({
      userId: ALICE_UID,
      studentName: "Alice Mondal",
      studentCode: "AD-2026-ALICE",
      courseId: "class_x_2027_28",
      courseTitle: "Class X Madhyamik (2027-28)",
      session: "2027-28",
      amountInr: 4900,
      utrReference: "UTR412345678901",
      upiIdUsed: "bhajaharigorai8@okhdfcbank",
      status: "PENDING",
      verifiedAmountInr: 0,
      masterCoursePayment: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot self-verify payment
  await assertFails(
    aliceDb.collection("payment_submissions").doc("pay_alice_1").update({
      status: "VERIFIED",
      verifiedAmountInr: 4900,
      updatedAt: pastDate(1000),
    })
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb.collection("payment_submissions").doc("pay_alice_2").set({
      userId: ALICE_UID,
      studentName: "Alice Mondal",
      studentCode: "AD-2026-ALICE",
      courseId: "class_x_2027_28",
      courseTitle: "Class X Madhyamik (2027-28)",
      session: "2027-28",
      amountInr: 4900,
      utrReference: "UTR412345678902",
      upiIdUsed: "bhajaharigorai8@okhdfcbank",
      status: "PENDING",
      verifiedAmountInr: 0,
      masterCoursePayment: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Filtered queries succeed; unfiltered list fails for student
  await assertSucceeds(
    aliceDb.collection("payment_submissions").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("payment_submissions").get());
  await assertFails(bobDb.collection("payment_submissions").doc("pay_alice_1").get());

  // Teacher verifies payment and activates enrollment
  await assertSucceeds(
    teacherDb.collection("payment_submissions").doc("pay_alice_1").update({
      status: "VERIFIED",
      verifiedAmountInr: 4900,
      receiptNumber: "RCP-AD-2026-001",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    teacherDb.collection("enrollments").doc(`${ALICE_UID}_class_x_2027_28`).update({
      status: "ACTIVE",
      masterCourseEligible: true,
      updatedAt: pastDate(1000),
    })
  );
});

test("Certificates & Study Materials: approved-only filtering and verification lookup", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("teachers").doc(TEACHER_UID).set({
      uid: TEACHER_UID,
      email: "teacher@alordishari.in",
      displayName: "Bhajahari Gorai",
      roleLabel: "TEACHER",
      createdAt: pastDate(10000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const ts = pastDate(5000);

  // Teacher creates one approved material and one draft material
  await assertSucceeds(
    teacherDb.collection("study_materials").doc("mat_approved").set({
      title: "Father's Help Summary",
      titleBn: "ফাদার্স হেল্প সারসংক্ষেপ",
      classLevel: "Class X",
      subject: "English",
      chapter: "Father's Help",
      topic: "Prose Unit 1",
      materialType: "NOTE",
      contentEn: "Swaminathan realizes his mistake.",
      contentBn: "স্বামীনাথন তার ভুল বুঝতে পারে।",
      vocabularyNote: "Conscience: বিবেক",
      approved: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    teacherDb.collection("study_materials").doc("mat_draft").set({
      title: "Draft Notes",
      titleBn: "খসড়া নোট",
      classLevel: "Class X",
      subject: "English",
      chapter: "Sea Fever",
      topic: "Poem",
      materialType: "NOTE",
      contentEn: "Unapproved draft",
      contentBn: "অপ্রকাশিত",
      vocabularyNote: "",
      approved: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student can list approved materials only; reading draft or unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("study_materials").where("approved", "==", true).get()
  );
  await assertFails(aliceDb.collection("study_materials").get());
  await assertFails(aliceDb.collection("study_materials").doc("mat_draft").get());

  // Certificate: student cannot directly issue; teacher issues; anyone signed in can verify issued cert by ID
  await assertFails(
    aliceDb.collection("certificates").doc("AD-CERT-2026-001").set({
      userId: ALICE_UID,
      certificateNumber: "AD-CERT-2026-001",
      studentName: "Alice Mondal",
      studentCode: "AD-2026-ALICE",
      courseId: "master_course",
      courseTitle: "Alor Dishari Master Course",
      classLevel: "Class X",
      session: "2027-28",
      certificateType: "COMPLETION",
      teacherName: "Bhajahari Gorai",
      teacherQualification: "M.A., B.Ed.",
      status: "ISSUED",
      issuedDateText: "26 Nov 2026",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    teacherDb.collection("certificates").doc("AD-CERT-2026-001").set({
      userId: ALICE_UID,
      certificateNumber: "AD-CERT-2026-001",
      studentName: "Alice Mondal",
      studentCode: "AD-2026-ALICE",
      courseId: "master_course",
      courseTitle: "Alor Dishari Master Course",
      classLevel: "Class X",
      session: "2027-28",
      certificateType: "COMPLETION",
      teacherName: "Bhajahari Gorai",
      teacherQualification: "M.A., B.Ed.",
      status: "ISSUED",
      issuedDateText: "26 Nov 2026",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("certificates").doc("AD-CERT-2026-001").get());
  await assertFails(bobDb.collection("certificates").get());
});
