package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiUiState
import com.example.data.AlorAiRepository
import com.example.data.AlorDishariRepository
import com.example.data.AppLanguage
import com.example.data.AttendanceRecord
import com.example.data.CertificateRecord
import com.example.data.CourseConfig
import com.example.data.CourseOffering
import com.example.data.EnrollmentRecord
import com.example.data.NoticeRecord
import com.example.data.PaymentSubmission
import com.example.data.StudyMaterial
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AuthenticatedViewModel(
    private val repository: AlorDishariRepository,
    private val aiRepository: AlorAiRepository,
    val currentUserId: String,
    val userEmail: String?,
    val emailVerified: Boolean
) : ViewModel() {

    private val _isTeacherOrAdmin = MutableStateFlow(false)
    val isTeacherOrAdmin: StateFlow<Boolean> = _isTeacherOrAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _verifiedCertLookup = MutableStateFlow<UiState<CertificateRecord?>?>(null)
    val verifiedCertLookup: StateFlow<UiState<CertificateRecord?>?> = _verifiedCertLookup.asStateFlow()

    // Admin streams activated only after privilege confirmation
    private val _adminUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminUsers: StateFlow<List<UserProfile>> = _adminUsers.asStateFlow()

    private val _adminEnrollments = MutableStateFlow<List<EnrollmentRecord>>(emptyList())
    val adminEnrollments: StateFlow<List<EnrollmentRecord>> = _adminEnrollments.asStateFlow()

    private val _adminPayments = MutableStateFlow<List<PaymentSubmission>>(emptyList())
    val adminPayments: StateFlow<List<PaymentSubmission>> = _adminPayments.asStateFlow()

    private val _adminCertificates = MutableStateFlow<List<CertificateRecord>>(emptyList())
    val adminCertificates: StateFlow<List<CertificateRecord>> = _adminCertificates.asStateFlow()

    private val _adminMaterials = MutableStateFlow<List<StudyMaterial>>(emptyList())
    val adminMaterials: StateFlow<List<StudyMaterial>> = _adminMaterials.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("Failed to load profile")

    val courseConfigsState: StateFlow<UiState<List<CourseConfig>>> =
        repository.observeCourses().toUiState("Failed to load courses")

    val enrollmentsState: StateFlow<UiState<List<EnrollmentRecord>>> =
        repository.observeMyEnrollments(currentUserId).toUiState("Failed to load enrollments")

    val paymentsState: StateFlow<UiState<List<PaymentSubmission>>> =
        repository.observeMyPayments(currentUserId).toUiState("Failed to load payments")

    val certificatesState: StateFlow<UiState<List<CertificateRecord>>> =
        repository.observeMyCertificates(currentUserId).toUiState("Failed to load certificates")

    val materialsState: StateFlow<UiState<List<StudyMaterial>>> =
        repository.observeApprovedMaterials().toUiState("Failed to load study materials")

    val noticesState: StateFlow<UiState<List<NoticeRecord>>> =
        repository.observePublishedNotices().toUiState("Failed to load notices")

    val testAttemptsState: StateFlow<UiState<List<TestAttempt>>> =
        repository.observeMyTestAttempts(currentUserId).toUiState("Failed to load test history")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeMyAttendance(currentUserId).toUiState("Failed to load attendance")

    init {
        viewModelScope.launch {
            val privileged = repository.checkIsAdminOrTeacher(currentUserId, userEmail, emailVerified)
            _isTeacherOrAdmin.value = privileged
            if (privileged) {
                startAdminCollectors()
            }
        }
    }

    private fun startAdminCollectors() {
        viewModelScope.launch {
            repository.observeAllUsersForAdmin()
                .catch { e -> unwrapFirestoreError(e) }
                .collect { _adminUsers.value = it }
        }
        viewModelScope.launch {
            repository.observeAllEnrollmentsForAdmin()
                .catch { e -> unwrapFirestoreError(e) }
                .collect { _adminEnrollments.value = it }
        }
        viewModelScope.launch {
            repository.observeAllPaymentsForAdmin()
                .catch { e -> unwrapFirestoreError(e) }
                .collect { _adminPayments.value = it }
        }
        viewModelScope.launch {
            repository.observeAllCertificatesForAdmin()
                .catch { e -> unwrapFirestoreError(e) }
                .collect { _adminCertificates.value = it }
        }
        viewModelScope.launch {
            repository.observeAllMaterialsForAdmin()
                .catch { e -> unwrapFirestoreError(e) }
                .collect { _adminMaterials.value = it }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun saveProfile(
        fullName: String,
        phone: String,
        guardianName: String,
        studentClass: String,
        roleSelection: String,
        preferredLanguage: String
    ) {
        viewModelScope.launch {
            repository.ensureOrCreateProfile(
                fullName, phone, guardianName, studentClass, roleSelection, preferredLanguage
            ).onSuccess {
                _actionMessage.value = "Profile saved successfully."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun submitEnrollmentAndUpiPayment(
        course: CourseOffering,
        studentName: String,
        studentCode: String,
        utrReference: String
    ) {
        viewModelScope.launch {
            repository.submitCourseEnrollmentAndPayment(
                course, studentName, studentCode, utrReference
            ).onSuccess {
                _actionMessage.value = "Payment submitted (PENDING verification by Bhajahari Gorai)."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Payment submission failed."
            }
        }
    }

    fun requestCertificate(
        studentName: String,
        studentCode: String,
        courseId: String,
        courseTitle: String,
        classLevel: String,
        session: String,
        certificateType: String
    ) {
        viewModelScope.launch {
            repository.requestCertificate(
                studentName, studentCode, courseId, courseTitle, classLevel, session, certificateType
            ).onSuccess { certNo ->
                _actionMessage.value = "Certificate request $certNo submitted for teacher approval."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Certificate request failed."
            }
        }
    }

    fun verifyCertificate(certNumber: String) {
        viewModelScope.launch {
            _verifiedCertLookup.value = UiState.Loading
            repository.verifyCertificateByNumber(certNumber)
                .onSuccess { record ->
                    _verifiedCertLookup.value = UiState.Success(record)
                }
                .onFailure { err ->
                    _verifiedCertLookup.value = UiState.Error(err.localizedMessage ?: "Lookup failed")
                }
        }
    }

    fun saveTestAttempt(
        testTitle: String,
        category: String,
        totalQuestions: Int,
        correct: Int,
        incorrect: Int,
        unanswered: Int,
        score: Int,
        accuracyPercent: Int,
        timeTakenSeconds: Int
    ) {
        viewModelScope.launch {
            repository.saveTestAttempt(
                testTitle, category, totalQuestions, correct, incorrect, unanswered,
                score, accuracyPercent, timeTakenSeconds
            ).onSuccess {
                _actionMessage.value = "Test result saved to your Progress dashboard."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not save test attempt."
            }
        }
    }

    fun askAlorAi(question: String, languageMode: AppLanguage) {
        if (question.isBlank()) return
        viewModelScope.launch {
            aiRepository.askAssistantStream(question.trim(), languageMode).collect { state ->
                _aiState.value = state
            }
        }
    }

    // Teacher & Admin actions
    fun adminVerifyPayment(payment: PaymentSubmission, approve: Boolean, rejectionReason: String = "") {
        viewModelScope.launch {
            repository.adminVerifyPayment(payment, approve, rejectionReason)
                .onSuccess {
                    _actionMessage.value = if (approve) "Payment verified & batch activated." else "Payment rejected."
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Action failed." }
        }
    }

    fun adminApproveStudent(userId: String, status: String, code: String) {
        viewModelScope.launch {
            repository.adminApproveStudent(userId, status, code)
                .onSuccess { _actionMessage.value = "Student status updated to $status." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Update failed." }
        }
    }

    fun adminUpdateCoursePrice(course: CourseOffering, price: Long, status: String) {
        viewModelScope.launch {
            repository.adminSaveCoursePrice(course, price, status)
                .onSuccess { _actionMessage.value = "${course.title} updated to ₹$price." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Course update failed." }
        }
    }

    fun adminUpdateCertificate(certId: String, newStatus: String, revokeReason: String? = null) {
        viewModelScope.launch {
            repository.adminUpdateCertificateStatus(certId, newStatus, revokeReason)
                .onSuccess { _actionMessage.value = "Certificate $certId marked $newStatus." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Certificate update failed." }
        }
    }

    fun adminPublishMaterial(
        title: String,
        titleBn: String,
        classLevel: String,
        chapter: String,
        contentEn: String,
        contentBn: String,
        vocabulary: String,
        approved: Boolean
    ) {
        viewModelScope.launch {
            repository.adminPublishStudyMaterial(
                title, titleBn, classLevel, chapter, contentEn, contentBn, vocabulary, approved
            ).onSuccess {
                _actionMessage.value = "Study material published."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to publish material."
            }
        }
    }

    fun adminMarkAttendance(
        studentUid: String,
        studentName: String,
        batchName: String,
        mode: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.adminMarkAttendance(studentUid, studentName, batchName, mode, status)
                .onSuccess { _actionMessage.value = "Attendance recorded for $studentName." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Attendance failed." }
        }
    }

    fun adminPublishNotice(title: String, titleBn: String, body: String, bodyBn: String) {
        viewModelScope.launch {
            repository.adminPublishNotice(title, titleBn, body, bodyBn)
                .onSuccess { _actionMessage.value = "Notice published." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Notice publish failed." }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                emit(UiState.Error(root.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private fun unwrapFirestoreError(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }
}
