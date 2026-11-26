package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val label: String) {
    EN("English"),
    BN("বাংলা"),
    BILINGUAL("EN + বাংলা")
}

@Keep
@IgnoreExtraProperties
data class RoleEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val roleLabel: String = "TEACHER",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val guardianName: String = "",
    val studentClass: String = "Class X",
    val role: String = "STUDENT",
    val accountStatus: String = "PENDING",
    val preferredLanguage: String = "BILINGUAL",
    val attendanceCount: Long = 0L,
    val studyStreakDays: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseConfig(
    @DocumentId val id: String = "",
    val title: String = "",
    val classLevel: String = "",
    val session: String = "",
    val priceInr: Long = 0L,
    val availabilityStatus: String = "OPEN",
    val availabilityNote: String = "",
    val teacherName: String = "Bhajahari Gorai",
    val description: String = "",
    val learningMode: String = "Online + Offline (Jamtora)",
    val masterCourse: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EnrollmentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentCode: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val session: String = "",
    val feeAmount: Long = 0L,
    val status: String = "PENDING",
    val masterCourseEligible: Boolean = false,
    val completionPercent: Long = 0L,
    val teacherApprovedCompletion: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentCode: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val session: String = "",
    val amountInr: Long = 0L,
    val utrReference: String = "",
    val upiIdUsed: String = InstitutionInfo.UPI_ID,
    val status: String = "PENDING",
    val verifiedAmountInr: Long = 0L,
    val rejectionReason: String? = null,
    val receiptNumber: String? = null,
    val masterCoursePayment: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CertificateRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val certificateNumber: String = "",
    val studentName: String = "",
    val studentCode: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val classLevel: String = "",
    val session: String = "",
    val certificateType: String = "ENROLLMENT",
    val teacherName: String = InstitutionInfo.TEACHER_NAME,
    val teacherQualification: String = InstitutionInfo.TEACHER_QUALIFICATION,
    val status: String = "REQUESTED",
    val revokeReason: String? = null,
    val issuedDateText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleBn: String = "",
    val classLevel: String = "Class X",
    val subject: String = "English",
    val chapter: String = "",
    val topic: String = "",
    val materialType: String = "NOTE",
    val contentEn: String = "",
    val contentBn: String = "",
    val vocabularyNote: String = "",
    val resourceUrl: String? = null,
    val approved: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testTitle: String = "",
    val category: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val incorrectCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val score: Long = 0L,
    val accuracyPercent: Long = 0L,
    val timeTakenSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val dateLabel: String = "",
    val batchName: String = "",
    val mode: String = "OFFLINE",
    val status: String = "PRESENT",
    val markedBy: String = InstitutionInfo.TEACHER_NAME,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleBn: String = "",
    val body: String = "",
    val bodyBn: String = "",
    val category: String = "GENERAL",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
