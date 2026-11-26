package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.configureAppCheck
import com.example.ui.AuthenticatedViewModel
import com.example.ui.UiState
import com.example.ui.components.AlorDishariTopBar
import com.example.ui.components.AuthPromptDialog
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileAndDashboardScreen
import com.example.ui.screens.TestEngineScreen
import com.example.ui.theme.AlorDishariTheme
import com.example.ui.theme.DeepNavy
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class AppDestination(val label: String, val tag: String) {
    HOME("Home", "nav_home"),
    COURSES("Courses", "nav_courses"),
    LEARN("Learn", "nav_learn"),
    TEST("Test", "nav_test"),
    CERTIFICATES("Certificates", "nav_certificates"),
    PROFILE("Profile", "nav_profile")
}

private data class NavTabItem(
    val destination: AppDestination,
    val icon: ImageVector
)

private val primaryNavTabs = listOf(
    NavTabItem(AppDestination.HOME, Icons.Default.Home),
    NavTabItem(AppDestination.COURSES, Icons.Default.School),
    NavTabItem(AppDestination.LEARN, Icons.AutoMirrored.Filled.MenuBook),
    NavTabItem(AppDestination.TEST, Icons.Default.Quiz),
    NavTabItem(AppDestination.PROFILE, Icons.Default.AccountCircle)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            AlorDishariAppRoot()
        }
    }
}

@Composable
private fun AlorDishariAppRoot() {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var language by rememberSaveable { mutableStateOf(AppLanguage.EN) }
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var openAiOnLearn by rememberSaveable { mutableStateOf(false) }

    var showAuthDialog by rememberSaveable { mutableStateOf(false) }
    var authDialogTitle by rememberSaveable { mutableStateOf("Sign in to ALOR DISHARI") }
    var authDialogSubtitle by rememberSaveable {
        mutableStateOf("Use your Google account to enroll in batches, submit UPI receipts, track attendance, and access ALOR AI.")
    }

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = this
        )
    }

    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        currentDestination = AppDestination.HOME
    }

    val openLoginPrompt: (String, String) -> Unit = { title, subtitle ->
        authDialogTitle = title
        authDialogSubtitle = subtitle
        showAuthDialog = true
    }

    AlorDishariTheme(darkTheme = isDarkTheme) {
        val user = currentUser
        if (user == null) {
            AlorDishariShell(
                language = language,
                isDarkTheme = isDarkTheme,
                currentDestination = currentDestination,
                isSignedIn = false,
                isTeacherOrAdmin = false,
                userEmail = null,
                userDisplayName = null,
                userProfile = null,
                courseConfigs = emptyList(),
                enrollments = emptyList(),
                payments = emptyList(),
                certificates = emptyList(),
                materials = emptyList(),
                notices = emptyList(),
                testAttempts = emptyList(),
                attendance = emptyList(),
                aiState = AiUiState.Idle,
                certLookupState = null,
                adminUsers = emptyList(),
                adminPayments = emptyList(),
                adminCertificates = emptyList(),
                adminMaterials = emptyList(),
                actionMessage = null,
                openAiOnLearn = openAiOnLearn,
                onClearOpenAiFlag = { openAiOnLearn = false },
                onClearActionMessage = {},
                onCycleLanguage = {
                    language = when (language) {
                        AppLanguage.EN -> AppLanguage.BN
                        AppLanguage.BN -> AppLanguage.BILINGUAL
                        AppLanguage.BILINGUAL -> AppLanguage.EN
                    }
                },
                onToggleTheme = { isDarkTheme = !isDarkTheme },
                onNavigate = { dest -> currentDestination = dest },
                onOpenAiAssistant = {
                    openLoginPrompt(
                        "Sign in for ALOR AI",
                        "Sign in with Google to ask English grammar, vocabulary, and Madhyamik prep questions."
                    )
                },
                onLoginClick = {
                    openLoginPrompt(
                        "Student & Teacher Login",
                        "Sign in with Google to access your enrollments, fees, attendance, and E-Certificates."
                    )
                },
                onRegisterClick = {
                    openLoginPrompt(
                        "Register at ALOR DISHARI",
                        "Create your student or parent account with Google Sign-In to join Jamtora Alor Dishari English Tuition."
                    )
                },
                onRequireSignIn = {
                    openLoginPrompt(
                        "Authentication Required",
                        "Please sign in with Google to access protected learning, payment, and certificate features."
                    )
                },
                onSubmitPayment = { _, _, _, _ -> },
                onRequestCertificate = { _, _, _, _, _, _, _ -> },
                onVerifyCertificate = {},
                onSaveTestAttempt = { _, _, _, _, _, _, _, _, _ -> },
                onAskAi = { _, _ -> },
                onSaveProfile = { _, _, _, _, _, _ -> },
                onAdminVerifyPayment = { _, _, _ -> },
                onAdminApproveStudent = { _, _, _ -> },
                onAdminUpdateCoursePrice = { _, _, _ -> },
                onAdminUpdateCertificate = { _, _, _ -> },
                onAdminPublishMaterial = { _, _, _, _, _, _, _, _ -> },
                onAdminMarkAttendance = { _, _, _, _, _ -> },
                onAdminPublishNotice = { _, _, _, _ -> }
            )
        } else {
            key(user.uid) {
                val authViewModel: AuthenticatedViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val appContext = context.applicationContext
                            AuthenticatedViewModel(
                                repository = AlorDishariRepository(appContext),
                                aiRepository = AlorAiRepository(),
                                currentUserId = user.uid,
                                userEmail = user.email,
                                emailVerified = user.isEmailVerified
                            )
                        }
                    }
                )

                val isTeacherOrAdmin by authViewModel.isTeacherOrAdmin.collectAsStateWithLifecycle()
                val profileState by authViewModel.profileState.collectAsStateWithLifecycle()
                val courseConfigsState by authViewModel.courseConfigsState.collectAsStateWithLifecycle()
                val enrollmentsState by authViewModel.enrollmentsState.collectAsStateWithLifecycle()
                val paymentsState by authViewModel.paymentsState.collectAsStateWithLifecycle()
                val certificatesState by authViewModel.certificatesState.collectAsStateWithLifecycle()
                val materialsState by authViewModel.materialsState.collectAsStateWithLifecycle()
                val noticesState by authViewModel.noticesState.collectAsStateWithLifecycle()
                val testAttemptsState by authViewModel.testAttemptsState.collectAsStateWithLifecycle()
                val attendanceState by authViewModel.attendanceState.collectAsStateWithLifecycle()
                val aiState by authViewModel.aiState.collectAsStateWithLifecycle()
                val certLookupState by authViewModel.verifiedCertLookup.collectAsStateWithLifecycle()
                val actionMessage by authViewModel.actionMessage.collectAsStateWithLifecycle()

                val adminUsers by authViewModel.adminUsers.collectAsStateWithLifecycle()
                val adminPayments by authViewModel.adminPayments.collectAsStateWithLifecycle()
                val adminCertificates by authViewModel.adminCertificates.collectAsStateWithLifecycle()
                val adminMaterials by authViewModel.adminMaterials.collectAsStateWithLifecycle()

                AlorDishariShell(
                    language = language,
                    isDarkTheme = isDarkTheme,
                    currentDestination = currentDestination,
                    isSignedIn = true,
                    isTeacherOrAdmin = isTeacherOrAdmin,
                    userEmail = user.email,
                    userDisplayName = user.displayName,
                    userProfile = (profileState as? UiState.Success)?.data,
                    courseConfigs = (courseConfigsState as? UiState.Success)?.data.orEmpty(),
                    enrollments = (enrollmentsState as? UiState.Success)?.data.orEmpty(),
                    payments = (paymentsState as? UiState.Success)?.data.orEmpty(),
                    certificates = (certificatesState as? UiState.Success)?.data.orEmpty(),
                    materials = (materialsState as? UiState.Success)?.data.orEmpty(),
                    notices = (noticesState as? UiState.Success)?.data.orEmpty(),
                    testAttempts = (testAttemptsState as? UiState.Success)?.data.orEmpty(),
                    attendance = (attendanceState as? UiState.Success)?.data.orEmpty(),
                    aiState = aiState,
                    certLookupState = certLookupState,
                    adminUsers = adminUsers,
                    adminPayments = adminPayments,
                    adminCertificates = adminCertificates,
                    adminMaterials = adminMaterials,
                    actionMessage = actionMessage,
                    openAiOnLearn = openAiOnLearn,
                    onClearOpenAiFlag = { openAiOnLearn = false },
                    onClearActionMessage = authViewModel::clearMessage,
                    onCycleLanguage = {
                        language = when (language) {
                            AppLanguage.EN -> AppLanguage.BN
                            AppLanguage.BN -> AppLanguage.BILINGUAL
                            AppLanguage.BILINGUAL -> AppLanguage.EN
                        }
                    },
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    onNavigate = { dest -> currentDestination = dest },
                    onOpenAiAssistant = {
                        openAiOnLearn = true
                        currentDestination = AppDestination.LEARN
                    },
                    onLoginClick = { currentDestination = AppDestination.PROFILE },
                    onRegisterClick = { currentDestination = AppDestination.PROFILE },
                    onRequireSignIn = {},
                    onSubmitPayment = authViewModel::submitEnrollmentAndUpiPayment,
                    onRequestCertificate = authViewModel::requestCertificate,
                    onVerifyCertificate = authViewModel::verifyCertificate,
                    onSaveTestAttempt = authViewModel::saveTestAttempt,
                    onAskAi = authViewModel::askAlorAi,
                    onSaveProfile = authViewModel::saveProfile,
                    onAdminVerifyPayment = authViewModel::adminVerifyPayment,
                    onAdminApproveStudent = authViewModel::adminApproveStudent,
                    onAdminUpdateCoursePrice = authViewModel::adminUpdateCoursePrice,
                    onAdminUpdateCertificate = authViewModel::adminUpdateCertificate,
                    onAdminPublishMaterial = authViewModel::adminPublishMaterial,
                    onAdminMarkAttendance = authViewModel::adminMarkAttendance,
                    onAdminPublishNotice = authViewModel::adminPublishNotice
                )
            }
        }

        if (showAuthDialog && currentUser == null) {
            AuthPromptDialog(
                title = authDialogTitle,
                subtitle = authDialogSubtitle,
                onDismiss = { showAuthDialog = false },
                onAuthSuccess = { showAuthDialog = false }
            )
        }
    }
}

@Composable
private fun AlorDishariShell(
    language: AppLanguage,
    isDarkTheme: Boolean,
    currentDestination: AppDestination,
    isSignedIn: Boolean,
    isTeacherOrAdmin: Boolean,
    userEmail: String?,
    userDisplayName: String?,
    userProfile: UserProfile?,
    courseConfigs: List<CourseConfig>,
    enrollments: List<EnrollmentRecord>,
    payments: List<PaymentSubmission>,
    certificates: List<CertificateRecord>,
    materials: List<StudyMaterial>,
    notices: List<NoticeRecord>,
    testAttempts: List<TestAttempt>,
    attendance: List<AttendanceRecord>,
    aiState: AiUiState,
    certLookupState: UiState<CertificateRecord?>?,
    adminUsers: List<UserProfile>,
    adminPayments: List<PaymentSubmission>,
    adminCertificates: List<CertificateRecord>,
    adminMaterials: List<StudyMaterial>,
    actionMessage: String?,
    openAiOnLearn: Boolean,
    onClearOpenAiFlag: () -> Unit,
    onClearActionMessage: () -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onRequireSignIn: () -> Unit,
    onSubmitPayment: (CourseOffering, String, String, String) -> Unit,
    onRequestCertificate: (String, String, String, String, String, String, String) -> Unit,
    onVerifyCertificate: (String) -> Unit,
    onSaveTestAttempt: (String, String, Int, Int, Int, Int, Int, Int, Int) -> Unit,
    onAskAi: (String, AppLanguage) -> Unit,
    onSaveProfile: (String, String, String, String, String, String) -> Unit,
    onAdminVerifyPayment: (PaymentSubmission, Boolean, String) -> Unit,
    onAdminApproveStudent: (String, String, String) -> Unit,
    onAdminUpdateCoursePrice: (CourseOffering, Long, String) -> Unit,
    onAdminUpdateCertificate: (String, String, String?) -> Unit,
    onAdminPublishMaterial: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onAdminMarkAttendance: (String, String, String, String, String) -> Unit,
    onAdminPublishNotice: (String, String, String, String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionMessage)
            onClearActionMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column(
                    modifier = Modifier
                        .background(DeepNavy)
                        .statusBarsPadding()
                ) {
                    AlorDishariTopBar(
                        language = language,
                        isDark = isDarkTheme,
                        isSignedIn = isSignedIn,
                        userDisplayName = userProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                        onCycleLanguage = onCycleLanguage,
                        onToggleTheme = onToggleTheme,
                        onLoginClick = onLoginClick,
                        onRegisterClick = onRegisterClick,
                        onProfileClick = { onNavigate(AppDestination.PROFILE) },
                        onHomeClick = { onNavigate(AppDestination.HOME) }
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        primaryNavTabs.forEach { tab ->
                            val selected = currentDestination == tab.destination ||
                                (tab.destination == AppDestination.PROFILE && currentDestination == AppDestination.CERTIFICATES)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(tab.destination) },
                                icon = { Icon(tab.icon, contentDescription = tab.destination.label) },
                                label = { Text(tab.destination.label) },
                                modifier = Modifier.testTag(tab.destination.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        primaryNavTabs.forEach { tab ->
                            val selected = currentDestination == tab.destination ||
                                (tab.destination == AppDestination.PROFILE && currentDestination == AppDestination.CERTIFICATES)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(tab.destination) },
                                icon = { Icon(tab.icon, contentDescription = tab.destination.label) },
                                label = { Text(tab.destination.label) },
                                modifier = Modifier.testTag(tab.destination.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            language = language,
                            notices = notices,
                            onExploreCourses = { onNavigate(AppDestination.COURSES) },
                            onOpenMadhyamik = { onNavigate(AppDestination.LEARN) },
                            onOpenCertificates = { onNavigate(AppDestination.CERTIFICATES) },
                            onOpenAiAssistant = onOpenAiAssistant,
                            onOpenDashboard = { onNavigate(AppDestination.PROFILE) }
                        )
                        AppDestination.COURSES -> CoursesScreen(
                            language = language,
                            isSignedIn = isSignedIn,
                            userProfile = userProfile,
                            courseOverrides = courseConfigs,
                            enrollments = enrollments,
                            payments = payments,
                            onRequireSignIn = onRequireSignIn,
                            onSubmitPayment = onSubmitPayment
                        )
                        AppDestination.LEARN -> LearnScreen(
                            language = language,
                            isSignedIn = isSignedIn,
                            approvedMaterials = materials,
                            aiState = aiState,
                            openAiInitially = openAiOnLearn,
                            onClearOpenAiFlag = onClearOpenAiFlag,
                            onRequireSignIn = onRequireSignIn,
                            onAskAi = onAskAi
                        )
                        AppDestination.TEST -> TestEngineScreen(
                            language = language,
                            isSignedIn = isSignedIn,
                            pastAttempts = testAttempts,
                            onRequireSignIn = onRequireSignIn,
                            onSaveAttempt = onSaveTestAttempt
                        )
                        AppDestination.CERTIFICATES -> CertificatesScreen(
                            language = language,
                            isSignedIn = isSignedIn,
                            userProfile = userProfile,
                            enrollments = enrollments,
                            myCertificates = certificates,
                            lookupState = certLookupState,
                            onRequireSignIn = onRequireSignIn,
                            onRequestCertificate = onRequestCertificate,
                            onVerifyCertificate = onVerifyCertificate
                        )
                        AppDestination.PROFILE -> ProfileAndDashboardScreen(
                            language = language,
                            isSignedIn = isSignedIn,
                            isTeacherOrAdmin = isTeacherOrAdmin,
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            userProfile = userProfile,
                            enrollments = enrollments,
                            payments = payments,
                            attendance = attendance,
                            testAttempts = testAttempts,
                            adminUsers = adminUsers,
                            adminPayments = adminPayments,
                            adminCertificates = adminCertificates,
                            adminMaterials = adminMaterials,
                            onSaveProfile = onSaveProfile,
                            onAdminVerifyPayment = onAdminVerifyPayment,
                            onAdminApproveStudent = onAdminApproveStudent,
                            onAdminUpdateCoursePrice = onAdminUpdateCoursePrice,
                            onAdminUpdateCertificate = onAdminUpdateCertificate,
                            onAdminPublishMaterial = onAdminPublishMaterial,
                            onAdminMarkAttendance = onAdminMarkAttendance,
                            onAdminPublishNotice = onAdminPublishNotice,
                            onOpenCertificates = { onNavigate(AppDestination.CERTIFICATES) }
                        )
                    }
                }
            }
        }
    }
}
