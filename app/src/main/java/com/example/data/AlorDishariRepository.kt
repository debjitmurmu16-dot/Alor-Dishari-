package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlorDishariRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    suspend fun checkIsAdminOrTeacher(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (email == InstitutionInfo.BOOTSTRAP_ADMIN_EMAIL && emailVerified) return true
        return try {
            val adminDoc = db.collection("admins").document(uid).get().await()
            if (adminDoc.exists()) return true
            val teacherDoc = db.collection("teachers").document(uid).get().await()
            teacherDoc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.GET, path, userId)
            }
            .collect { emit(it) }
    }

    fun observeCourses(): Flow<List<CourseConfig>> =
        db.collection("courses")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    CourseConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "courses", auth.currentUser?.uid)
            }

    fun observeMyEnrollments(userId: String): Flow<List<EnrollmentRecord>> =
        db.collection("enrollments")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    EnrollmentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "enrollments", userId)
            }

    fun observeMyPayments(userId: String): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    PaymentSubmission::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "payment_submissions", userId)
            }

    fun observeMyCertificates(userId: String): Flow<List<CertificateRecord>> =
        db.collection("certificates")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    CertificateRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "certificates", userId)
            }

    fun observeApprovedMaterials(): Flow<List<StudyMaterial>> =
        db.collection("study_materials")
            .whereEqualTo("approved", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    StudyMaterial::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "study_materials", auth.currentUser?.uid)
            }

    fun observePublishedNotices(): Flow<List<NoticeRecord>> =
        db.collection("notices")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    NoticeRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "notices", auth.currentUser?.uid)
            }

    fun observeMyTestAttempts(userId: String): Flow<List<TestAttempt>> =
        db.collection("test_attempts")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    TestAttempt::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "test_attempts", userId)
            }

    fun observeMyAttendance(userId: String): Flow<List<AttendanceRecord>> =
        db.collection("attendance_records")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    AttendanceRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "attendance_records", userId)
            }

    // Teacher / Admin streams (only collected when isTeacher == true)
    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "users", auth.currentUser?.uid)
            }

    fun observeAllEnrollmentsForAdmin(): Flow<List<EnrollmentRecord>> =
        db.collection("enrollments")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    EnrollmentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "enrollments", auth.currentUser?.uid)
            }

    fun observeAllPaymentsForAdmin(): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    PaymentSubmission::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "payment_submissions", auth.currentUser?.uid)
            }

    fun observeAllCertificatesForAdmin(): Flow<List<CertificateRecord>> =
        db.collection("certificates")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    CertificateRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "certificates", auth.currentUser?.uid)
            }

    fun observeAllMaterialsForAdmin(): Flow<List<StudyMaterial>> =
        db.collection("study_materials")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    StudyMaterial::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "study_materials", auth.currentUser?.uid)
            }

    suspend fun ensureOrCreateProfile(
        fullName: String,
        phone: String,
        guardianName: String,
        studentClass: String,
        roleSelection: String,
        preferredLanguage: String
    ): Result<Unit> = runMutation(OperationType.WRITE, "users") {
        val uid = requireUserId()
        val email = auth.currentUser?.email ?: ""
        val cleanName = fullName.trim().ifBlank { auth.currentUser?.displayName ?: "Student" }.take(100)
        require(cleanName.length >= 2) { "Full name must be at least 2 characters." }
        val safeRole = if (roleSelection == "PARENT") "PARENT" else "STUDENT"
        val docRef = db.collection("users").document(uid)
        val existing = docRef.get().await()
        if (existing.exists()) {
            docRef.update(
                mapOf(
                    "fullName" to cleanName,
                    "phone" to phone.trim().take(20),
                    "guardianName" to guardianName.trim().take(100),
                    "studentClass" to studentClass,
                    "preferredLanguage" to preferredLanguage,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            val studentCode = "AD-${uid.take(6).uppercase(Locale.US)}"
            val payload = mapOf(
                "userId" to uid,
                "studentCode" to studentCode,
                "fullName" to cleanName,
                "email" to email.take(150),
                "phone" to phone.trim().take(20),
                "guardianName" to guardianName.trim().take(100),
                "studentClass" to studentClass,
                "role" to safeRole,
                "accountStatus" to "PENDING",
                "preferredLanguage" to preferredLanguage,
                "attendanceCount" to 0L,
                "studyStreakDays" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        }
    }

    suspend fun submitCourseEnrollmentAndPayment(
        course: CourseOffering,
        studentName: String,
        studentCode: String,
        utrReference: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "payment_submissions") {
        val uid = requireUserId()
        val cleanUtr = utrReference.trim()
        require(cleanUtr.length in 6..60) { "Please enter a valid UTR / UPI reference (6–60 chars)." }
        val enrollmentId = "${uid}_${course.id}"
        val enrollRef = db.collection("enrollments").document(enrollmentId)
        val existingEnroll = enrollRef.get().await()
        if (!existingEnroll.exists()) {
            enrollRef.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
                    "studentCode" to studentCode.ifBlank { "AD-${uid.take(6).uppercase(Locale.US)}" },
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(120),
                    "session" to course.session.take(30),
                    "feeAmount" to course.priceInr,
                    "status" to "PENDING",
                    "masterCourseEligible" to false,
                    "completionPercent" to 0L,
                    "teacherApprovedCompletion" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        val paymentId = "pay_${uid.take(8)}_${System.currentTimeMillis()}"
        db.collection("payment_submissions").document(paymentId).set(
            mapOf(
                "userId" to uid,
                "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
                "studentCode" to studentCode.ifBlank { "AD-${uid.take(6).uppercase(Locale.US)}" },
                "courseId" to course.id,
                "courseTitle" to course.title.take(120),
                "session" to course.session.take(30),
                "amountInr" to course.priceInr,
                "utrReference" to cleanUtr,
                "upiIdUsed" to InstitutionInfo.UPI_ID,
                "status" to "PENDING",
                "verifiedAmountInr" to 0L,
                "masterCoursePayment" to course.masterCourse,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun requestCertificate(
        studentName: String,
        studentCode: String,
        courseId: String,
        courseTitle: String,
        classLevel: String,
        session: String,
        certificateType: String
    ): Result<String> = runMutationWithValue(OperationType.CREATE, "certificates") {
        val uid = requireUserId()
        val certNum = "AD-CERT-${System.currentTimeMillis() % 1000000}"
        val dateText = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        db.collection("certificates").document(certNum).set(
            mapOf(
                "userId" to uid,
                "certificateNumber" to certNum,
                "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
                "studentCode" to studentCode.ifBlank { "AD-${uid.take(6).uppercase(Locale.US)}" },
                "courseId" to courseId,
                "courseTitle" to courseTitle.take(120),
                "classLevel" to classLevel.take(40),
                "session" to session.take(30),
                "certificateType" to certificateType,
                "teacherName" to InstitutionInfo.TEACHER_NAME,
                "teacherQualification" to InstitutionInfo.TEACHER_QUALIFICATION,
                "status" to "REQUESTED",
                "issuedDateText" to dateText,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        certNum
    }

    suspend fun verifyCertificateByNumber(certNumber: String): Result<CertificateRecord?> =
        runMutationWithValue(OperationType.GET, "certificates/$certNumber") {
            requireUserId()
            val clean = certNumber.trim()
            require(clean.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid certificate ID format." }
            val doc = db.collection("certificates").document(clean).get().await()
            if (!doc.exists()) null
            else doc.toObject(CertificateRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    suspend fun saveTestAttempt(
        testTitle: String,
        category: String,
        totalQuestions: Int,
        correctCount: Int,
        incorrectCount: Int,
        unansweredCount: Int,
        score: Int,
        accuracyPercent: Int,
        timeTakenSeconds: Int
    ): Result<Unit> = runMutation(OperationType.CREATE, "test_attempts") {
        val uid = requireUserId()
        val id = "att_${uid.take(8)}_${System.currentTimeMillis()}"
        db.collection("test_attempts").document(id).set(
            mapOf(
                "userId" to uid,
                "testTitle" to testTitle.take(140),
                "category" to category.take(80),
                "totalQuestions" to totalQuestions.toLong(),
                "correctCount" to correctCount.toLong(),
                "incorrectCount" to incorrectCount.toLong(),
                "unansweredCount" to unansweredCount.toLong(),
                "score" to score.toLong(),
                "accuracyPercent" to accuracyPercent.toLong(),
                "timeTakenSeconds" to timeTakenSeconds.toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateEnrollmentProgress(enrollmentId: String, percent: Long): Result<Unit> =
        runMutation(OperationType.UPDATE, "enrollments/$enrollmentId") {
            requireUserId()
            val clamped = percent.coerceIn(0L, 100L)
            db.collection("enrollments").document(enrollmentId).update(
                mapOf(
                    "completionPercent" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // Teacher & Admin Operations
    suspend fun adminVerifyPayment(
        payment: PaymentSubmission,
        approve: Boolean,
        rejectionReason: String = ""
    ): Result<Unit> = runMutation(OperationType.UPDATE, "payment_submissions/${payment.id}") {
        requireUserId()
        val receiptNo = "RCP-${System.currentTimeMillis() % 1000000}"
        val payUpdate = mutableMapOf<String, Any>(
            "status" to if (approve) "VERIFIED" else "REJECTED",
            "verifiedAmountInr" to if (approve) payment.amountInr else 0L,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (approve) {
            payUpdate["receiptNumber"] = receiptNo
        } else {
            payUpdate["rejectionReason"] = rejectionReason.trim().ifBlank { "UTR verification failed" }.take(250)
        }
        db.collection("payment_submissions").document(payment.id).update(payUpdate).await()

        val enrollmentId = "${payment.userId}_${payment.courseId}"
        val enrollRef = db.collection("enrollments").document(enrollmentId)
        if (enrollRef.get().await().exists()) {
            enrollRef.update(
                mapOf(
                    "status" to if (approve) "ACTIVE" else "REJECTED",
                    "masterCourseEligible" to (approve && !payment.masterCoursePayment),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun adminApproveStudent(userId: String, status: String, customCode: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$userId") {
            requireUserId()
            db.collection("users").document(userId).update(
                mapOf(
                    "accountStatus" to status,
                    "studentCode" to customCode.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminSaveCoursePrice(course: CourseOffering, newPriceInr: Long, newStatus: String): Result<Unit> =
        runMutation(OperationType.WRITE, "courses/${course.id}") {
            requireUserId()
            require(newPriceInr in 1L..100000L) { "Price must be between ₹1 and ₹1,00,000." }
            db.collection("courses").document(course.id).set(
                mapOf(
                    "title" to course.title,
                    "classLevel" to course.classLevel,
                    "session" to course.session,
                    "priceInr" to newPriceInr,
                    "availabilityStatus" to newStatus,
                    "availabilityNote" to when (newStatus) {
                        "AFTER_TEST_EXAM" -> "Available only after the Test Exam"
                        "CLOSED" -> "Admissions Closed"
                        else -> "Admissions Open"
                    },
                    "teacherName" to InstitutionInfo.TEACHER_NAME,
                    "description" to course.description,
                    "learningMode" to course.learningMode,
                    "masterCourse" to course.masterCourse,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun adminUpdateCertificateStatus(
        certId: String,
        newStatus: String,
        revokeReason: String? = null
    ): Result<Unit> = runMutation(OperationType.UPDATE, "certificates/$certId") {
        requireUserId()
        val dateText = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val map = mutableMapOf<String, Any>(
            "status" to newStatus,
            "issuedDateText" to dateText,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (newStatus == "REVOKED" && !revokeReason.isNullOrBlank()) {
            map["revokeReason"] = revokeReason.trim().take(250)
        }
        db.collection("certificates").document(certId).update(map).await()
    }

    suspend fun adminPublishStudyMaterial(
        title: String,
        titleBn: String,
        classLevel: String,
        chapter: String,
        contentEn: String,
        contentBn: String,
        vocabulary: String,
        approved: Boolean
    ): Result<Unit> = runMutation(OperationType.CREATE, "study_materials") {
        requireUserId()
        val id = "mat_${System.currentTimeMillis()}"
        db.collection("study_materials").document(id).set(
            mapOf(
                "title" to title.trim().take(160),
                "titleBn" to titleBn.trim().take(160),
                "classLevel" to classLevel,
                "subject" to "English",
                "chapter" to chapter.trim().ifBlank { "General" }.take(120),
                "topic" to title.trim().take(120),
                "materialType" to "NOTE",
                "contentEn" to contentEn.trim().take(8000),
                "contentBn" to contentBn.trim().take(8000),
                "vocabularyNote" to vocabulary.trim().take(2000),
                "approved" to approved,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun adminMarkAttendance(
        studentUid: String,
        studentName: String,
        batchName: String,
        mode: String,
        status: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "attendance_records") {
        requireUserId()
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val id = "att_${studentUid.take(8)}_${System.currentTimeMillis()}"
        db.collection("attendance_records").document(id).set(
            mapOf(
                "userId" to studentUid,
                "studentName" to studentName.trim().take(100),
                "dateLabel" to dateLabel,
                "batchName" to batchName.trim().take(80),
                "mode" to mode,
                "status" to status,
                "markedBy" to InstitutionInfo.TEACHER_NAME,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun adminPublishNotice(
        title: String,
        titleBn: String,
        body: String,
        bodyBn: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "notices") {
        requireUserId()
        val id = "notice_${System.currentTimeMillis()}"
        db.collection("notices").document(id).set(
            mapOf(
                "title" to title.trim().take(150),
                "titleBn" to titleBn.trim().take(150),
                "body" to body.trim().take(2000),
                "bodyBn" to bodyBn.trim().take(2000),
                "category" to "ANNOUNCEMENT",
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun logAndRethrowIfNeeded(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String?
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    private suspend inline fun runMutation(
        op: OperationType,
        path: String,
        crossinline block: suspend () -> Unit
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    private suspend inline fun <T> runMutationWithValue(
        op: OperationType,
        path: String,
        crossinline block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
