package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AdmissionMode
import com.example.data.AppLanguage
import com.example.data.AttendanceRecord
import com.example.data.CertificateRecord
import com.example.data.CourseOffering
import com.example.data.EnrollmentRecord
import com.example.data.InstitutionCatalog
import com.example.data.InstitutionInfo
import com.example.data.PaymentSubmission
import com.example.data.StudyMaterial
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.example.data.signOutUser
import com.example.ui.UiState
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.StatusPill
import com.example.ui.components.biText
import com.example.ui.theme.BengaliSansFamily
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.PureWhite
import com.example.util.CertificatePdfGenerator
import com.example.util.QrCodeMatrixView

@Composable
fun CertificatesScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    userProfile: UserProfile?,
    enrollments: List<EnrollmentRecord>,
    myCertificates: List<CertificateRecord>,
    lookupState: UiState<CertificateRecord?>?,
    onRequireSignIn: () -> Unit,
    onRequestCertificate: (String, String, String, String, String, String, String) -> Unit,
    onVerifyCertificate: (String) -> Unit
) {
    val context = LocalContext.current
    var verifyIdInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = biText(language, "Digital E-Certificate System", "ডিজিটাল ই-সার্টিফিকেট সিস্টেম"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = BengaliSansFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Official institutional mark of ${InstitutionInfo.INSTITUTION_NAME}. Teacher approval is required before official issue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Certificate Online Verification Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = GoldDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Certificate Authenticity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = verifyIdInput,
                                onValueChange = { verifyIdInput = it },
                                label = { Text("Certificate Number (e.g. AD-CERT-...)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cert_verify_input")
                            )
                            Button(
                                onClick = {
                                    if (!isSignedIn) onRequireSignIn()
                                    else if (verifyIdInput.isNotBlank()) onVerifyCertificate(verifyIdInput.trim())
                                },
                                modifier = Modifier.testTag("cert_verify_btn")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Verify")
                            }
                        }

                        when (lookupState) {
                            is UiState.Success -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                val found = lookupState.data
                                if (found == null) {
                                    StatusPill("No certificate found for that ID", positive = false)
                                } else {
                                    StatusPill(
                                        text = "${found.status} — ${found.studentName} (${found.courseTitle})",
                                        positive = found.status == "ISSUED",
                                        warning = found.status == "REQUESTED"
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(lookupState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            else -> Unit
                        }
                    }
                }
            }

            if (!isSignedIn) {
                item {
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Sign in to Request, Preview & Download Your Certificates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = onRequireSignIn, modifier = Modifier.fillMaxWidth()) {
                                Text("Sign in with Google")
                            }
                        }
                    }
                }
            } else {
                // Apply for certificate from active enrollments
                val activeEnrollments = enrollments.filter { it.status == "ACTIVE" || it.status == "COMPLETED" }
                if (activeEnrollments.isNotEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Apply for Official Certificate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                activeEnrollments.forEach { enroll ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(enroll.courseTitle, fontWeight = FontWeight.SemiBold)
                                            Text("Session ${enroll.session}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    onRequestCertificate(
                                                        userProfile?.fullName?.ifBlank { enroll.studentName } ?: enroll.studentName,
                                                        userProfile?.studentCode?.ifBlank { enroll.studentCode } ?: enroll.studentCode,
                                                        enroll.courseId,
                                                        enroll.courseTitle,
                                                        userProfile?.studentClass ?: "Class X",
                                                        enroll.session,
                                                        "ENROLLMENT"
                                                    )
                                                }
                                            ) {
                                                Text("Enrollment")
                                            }
                                            Button(
                                                onClick = {
                                                    onRequestCertificate(
                                                        userProfile?.fullName?.ifBlank { enroll.studentName } ?: enroll.studentName,
                                                        userProfile?.studentCode?.ifBlank { enroll.studentCode } ?: enroll.studentCode,
                                                        enroll.courseId,
                                                        enroll.courseTitle,
                                                        userProfile?.studentClass ?: "Class X",
                                                        enroll.session,
                                                        "COMPLETION"
                                                    )
                                                },
                                                enabled = enroll.teacherApprovedCompletion
                                            ) {
                                                Text("Completion")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(myCertificates, key = { it.id }) { cert ->
                    CertificatePreviewCard(
                        cert = cert,
                        onDownloadPdf = {
                            CertificatePdfGenerator.generateAndSharePdf(context, cert)
                                .onFailure { err ->
                                    Toast.makeText(context, err.localizedMessage ?: "PDF export failed", Toast.LENGTH_SHORT).show()
                                }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CertificatePreviewCard(
    cert: CertificateRecord,
    onDownloadPdf: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = IvorySurface, contentColor = DeepNavy),
        border = BorderStroke(3.dp, DeepNavy)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            color = IvorySurface,
            border = BorderStroke(1.5.dp, GoldPrimary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_institution_seal),
                        contentDescription = "Institutional Hallmark",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    StatusPill(
                        text = cert.status,
                        positive = cert.status == "ISSUED",
                        warning = cert.status == "REQUESTED"
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = InstitutionInfo.INSTITUTION_NAME,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (cert.certificateType == "COMPLETION") "CERTIFICATE OF COMPLETION" else "CERTIFICATE OF ENROLLMENT",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldDeep,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (cert.certificateType == "COMPLETION") {
                        "This is to certify that ${cert.studentName} has successfully completed the ${cert.courseTitle} offered by Jamtora Alor Dishari English Tuition under the guidance of ${cert.teacherName}."
                    } else {
                        "This is to certify that ${cert.studentName} is enrolled in the ${cert.courseTitle} offered by Jamtora Alor Dishari English Tuition under the guidance of ${cert.teacherName}."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = BengaliSansFamily,
                    textAlign = TextAlign.Center,
                    color = DeepNavy
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Cert No: ${cert.certificateNumber}", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                        Text("Student ID: ${cert.studentCode}", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                        Text("Date: ${cert.issuedDateText}", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                        Text("${cert.teacherName} (${cert.teacherQualification})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepNavy)
                    }
                    QrCodeMatrixView(
                        payload = "ALOR_DISHARI|CERT=${cert.certificateNumber}|STATUS=${cert.status}",
                        size = 84.dp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDownloadPdf,
                    enabled = cert.status == "ISSUED",
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (cert.status == "ISSUED") "Download / Print A4 PDF" else "Awaiting Teacher Approval")
                }
            }
        }
    }
}

@Composable
fun ProfileAndDashboardScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    isTeacherOrAdmin: Boolean,
    userEmail: String?,
    userDisplayName: String?,
    userProfile: UserProfile?,
    enrollments: List<EnrollmentRecord>,
    payments: List<PaymentSubmission>,
    attendance: List<AttendanceRecord>,
    testAttempts: List<TestAttempt>,
    adminUsers: List<UserProfile>,
    adminPayments: List<PaymentSubmission>,
    adminCertificates: List<CertificateRecord>,
    adminMaterials: List<StudyMaterial>,
    onSaveProfile: (String, String, String, String, String, String) -> Unit,
    onAdminVerifyPayment: (PaymentSubmission, Boolean, String) -> Unit,
    onAdminApproveStudent: (String, String, String) -> Unit,
    onAdminUpdateCoursePrice: (CourseOffering, Long, String) -> Unit,
    onAdminUpdateCertificate: (String, String, String?) -> Unit,
    onAdminPublishMaterial: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onAdminMarkAttendance: (String, String, String, String, String) -> Unit,
    onAdminPublishNotice: (String, String, String, String) -> Unit,
    onOpenCertificates: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authError by remember { mutableStateOf<String?>(null) }
    var showAdminTab by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!isSignedIn) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_institution_seal),
                                contentDescription = "Alor Dishari Seal",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Student, Parent & Teacher Portal",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sign in with Google to access your enrollments, UPI payment receipts, attendance, ₹1 SHAKTIMAN COURSE, E-Certificates, and ALOR AI Assistant.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (authError != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(authError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            GoogleSignInButton(
                                label = "Sign in with Google",
                                onAuthSuccess = { authError = null },
                                onAuthError = { authError = it }
                            )
                        }
                    }
                }
            } else {
                // Header + Mode Switcher for Teacher/Admin
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = PureWhite),
                        border = BorderStroke(1.dp, GoldPrimary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = userProfile?.fullName?.ifBlank { userDisplayName ?: "Student" }
                                            ?: userDisplayName ?: "Student",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${userProfile?.studentCode ?: "ID Pending"} • ${userProfile?.studentClass ?: "Class X"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = userEmail ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.7f)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { signOutUser(credentialManager, scope) },
                                    border = BorderStroke(1.dp, GoldPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(Icons.Default.Logout, contentDescription = "Sign Out", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sign Out")
                                }
                            }
                            if (isTeacherOrAdmin) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !showAdminTab,
                                        onClick = { showAdminTab = false },
                                        label = { Text("Student View") }
                                    )
                                    FilterChip(
                                        selected = showAdminTab,
                                        onClick = { showAdminTab = true },
                                        leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text("Bhajahari Gorai Admin") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (isTeacherOrAdmin && showAdminTab) {
                    item {
                        TeacherAdminDashboardSection(
                            adminUsers = adminUsers,
                            adminPayments = adminPayments,
                            adminCertificates = adminCertificates,
                            adminMaterials = adminMaterials,
                            onVerifyPayment = onAdminVerifyPayment,
                            onApproveStudent = onAdminApproveStudent,
                            onUpdateCoursePrice = onAdminUpdateCoursePrice,
                            onUpdateCertificate = onAdminUpdateCertificate,
                            onPublishMaterial = onAdminPublishMaterial,
                            onMarkAttendance = onAdminMarkAttendance,
                            onPublishNotice = onAdminPublishNotice
                        )
                    }
                } else {
                    // Student Dashboard Summary
                    item {
                        val activeCount = enrollments.count { it.status == "ACTIVE" || it.status == "COMPLETED" }
                        val masterUnlocked = enrollments.any { !it.courseId.contains("master") && (it.status == "ACTIVE" || it.status == "COMPLETED") }
                        val presentCount = attendance.count { it.status == "PRESENT" }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile("Enrolled Batches", "$activeCount", Modifier.weight(1f))
                            StatTile("Tests Taken", "${testAttempts.size}", Modifier.weight(1f))
                            StatTile("Present Days", "$presentCount", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (masterUnlocked) "₹1 SHAKTIMAN COURSE: Unlocked" else "₹1 SHAKTIMAN COURSE: Locked",
                                positive = masterUnlocked,
                                warning = !masterUnlocked
                            )
                            OutlinedButton(onClick = onOpenCertificates) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("My Certificates")
                            }
                        }
                    }

                    // Registration / Profile Form
                    item {
                        StudentRegistrationCard(
                            existing = userProfile,
                            fallbackName = userDisplayName ?: "",
                            language = language,
                            onSave = onSaveProfile
                        )
                    }

                    if (attendance.isNotEmpty()) {
                        item {
                            Text("Attendance History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(attendance.take(6), key = { it.id }) { rec ->
                            Card(shape = RoundedCornerShape(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${rec.dateLabel} • ${rec.batchName} (${rec.mode})")
                                    StatusPill(rec.status, positive = rec.status == "PRESENT")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StudentRegistrationCard(
    existing: UserProfile?,
    fallbackName: String,
    language: AppLanguage,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var fullName by remember(existing) { mutableStateOf(existing?.fullName?.ifBlank { fallbackName } ?: fallbackName) }
    var phone by remember(existing) { mutableStateOf(existing?.phone ?: "") }
    var guardianName by remember(existing) { mutableStateOf(existing?.guardianName ?: "") }
    var studentClass by remember(existing) { mutableStateOf(existing?.studentClass ?: "Class X") }
    var roleSelection by remember(existing) { mutableStateOf(existing?.role?.takeIf { it == "PARENT" } ?: "STUDENT") }

    val classList = listOf("Class V", "Class VI", "Class VII", "Class VIII", "Class IX", "Class X", "Class XI", "Class XII")

    Card(shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Student Registration & Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(existing?.accountStatus ?: "NEW", positive = existing?.accountStatus == "APPROVED", warning = existing?.accountStatus != "APPROVED")
            }
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name (supports বাংলা / English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp Number") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = guardianName, onValueChange = { guardianName = it }, label = { Text("Guardian Name") }, modifier = Modifier.fillMaxWidth())

            Text("Select Class:", style = MaterialTheme.typography.labelMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                classList.forEach { cls ->
                    FilterChip(selected = studentClass == cls, onClick = { studentClass = cls }, label = { Text(cls) })
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = roleSelection == "STUDENT", onClick = { roleSelection = "STUDENT" }, label = { Text("Student") })
                FilterChip(selected = roleSelection == "PARENT", onClick = { roleSelection = "PARENT" }, label = { Text("Parent") })
            }

            Button(
                onClick = { onSave(fullName, phone, guardianName, studentClass, roleSelection, language.name) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Registration Details")
            }
        }
    }
}

@Composable
private fun TeacherAdminDashboardSection(
    adminUsers: List<UserProfile>,
    adminPayments: List<PaymentSubmission>,
    adminCertificates: List<CertificateRecord>,
    adminMaterials: List<StudyMaterial>,
    onVerifyPayment: (PaymentSubmission, Boolean, String) -> Unit,
    onApproveStudent: (String, String, String) -> Unit,
    onUpdateCoursePrice: (CourseOffering, Long, String) -> Unit,
    onUpdateCertificate: (String, String, String?) -> Unit,
    onPublishMaterial: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onMarkAttendance: (String, String, String, String, String) -> Unit,
    onPublishNotice: (String, String, String, String) -> Unit
) {
    var adminTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Payments", "Students", "Courses", "Certificates", "Content", "Notices")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(selected = adminTab == idx, onClick = { adminTab = idx }, label = { Text(label) })
            }
        }

        when (adminTab) {
            0 -> {
                val totalCollected = adminPayments.filter { it.status == "VERIFIED" }.sumOf { it.verifiedAmountInr }
                Text("Total Verified Fees: ₹$totalCollected", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                adminPayments.forEach { p ->
                    var rejectNote by remember(p.id) { mutableStateOf("") }
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${p.studentName} (${p.studentCode})", fontWeight = FontWeight.Bold)
                                StatusPill(p.status, positive = p.status == "VERIFIED", warning = p.status == "PENDING")
                            }
                            Text("${p.courseTitle} • ₹${p.amountInr} • UTR: ${p.utrReference}", style = MaterialTheme.typography.bodySmall)
                            if (p.status == "PENDING") {
                                OutlinedTextField(value = rejectNote, onValueChange = { rejectNote = it }, label = { Text("Rejection reason (if rejecting)") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onVerifyPayment(p, true, "") }, modifier = Modifier.weight(1f)) {
                                        Text("Verify & Activate")
                                    }
                                    OutlinedButton(onClick = { onVerifyPayment(p, false, rejectNote) }, modifier = Modifier.weight(1f)) {
                                        Text("Reject")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                adminUsers.forEach { u ->
                    var code by remember(u.id) { mutableStateOf(u.studentCode) }
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${u.fullName} (${u.studentClass})", fontWeight = FontWeight.Bold)
                                StatusPill(u.accountStatus, positive = u.accountStatus == "APPROVED", warning = u.accountStatus == "PENDING")
                            }
                            Text("Email: ${u.email} • Phone: ${u.phone}", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Student ID") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onApproveStudent(u.userId, "APPROVED", code) }, modifier = Modifier.weight(1f)) {
                                    Text("Approve")
                                }
                                OutlinedButton(onClick = { onMarkAttendance(u.userId, u.fullName, u.studentClass, "OFFLINE", "PRESENT") }, modifier = Modifier.weight(1f)) {
                                    Text("Mark Present")
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                InstitutionCatalog.officialCourses
                    .filter { it.admissionMode != AdmissionMode.DIRECT_ENQUIRY }
                    .forEach { c ->
                    var priceText by remember(c.id) { mutableStateOf(c.priceInr.toString()) }
                    var avail by remember(c.id) { mutableStateOf(c.availabilityStatus) }
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${c.title} (${c.session})", fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price (INR)") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("OPEN", "AFTER_TEST_EXAM", "CLOSED").forEach { st ->
                                    FilterChip(selected = avail == st, onClick = { avail = st }, label = { Text(st) })
                                }
                            }
                            Button(onClick = {
                                val parsed = priceText.toLongOrNull() ?: c.priceInr
                                onUpdateCoursePrice(c, parsed, avail)
                            }) {
                                Text("Save Course Price")
                            }
                        }
                    }
                }
            }
            3 -> {
                adminCertificates.forEach { cert ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${cert.certificateNumber} — ${cert.studentName}", fontWeight = FontWeight.Bold)
                                StatusPill(cert.status, positive = cert.status == "ISSUED", warning = cert.status == "REQUESTED")
                            }
                            Text("${cert.courseTitle} (${cert.certificateType})", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateCertificate(cert.id, "ISSUED", null) }, modifier = Modifier.weight(1f)) {
                                    Text("Approve & Issue")
                                }
                                OutlinedButton(onClick = { onUpdateCertificate(cert.id, "REVOKED", "Revoked by teacher") }, modifier = Modifier.weight(1f)) {
                                    Text("Revoke")
                                }
                            }
                        }
                    }
                }
            }
            4 -> {
                var title by remember { mutableStateOf("") }
                var titleBn by remember { mutableStateOf("") }
                var chapter by remember { mutableStateOf("Father's Help") }
                var contentEn by remember { mutableStateOf("") }
                var contentBn by remember { mutableStateOf("") }
                var vocab by remember { mutableStateOf("") }
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Publish Approved Bilingual Note (${adminMaterials.size} total)", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title (English)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = contentEn, onValueChange = { contentEn = it }, label = { Text("English Explanation") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = contentBn, onValueChange = { contentBn = it }, label = { Text("বাংলা ব্যাখ্যা") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = vocab, onValueChange = { vocab = it }, label = { Text("Vocabulary Notes") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (title.isNotBlank() && contentEn.isNotBlank()) {
                                    onPublishMaterial(title, titleBn, "Class X", chapter, contentEn, contentBn, vocab, true)
                                    title = ""; titleBn = ""; contentEn = ""; contentBn = ""; vocab = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Approve & Publish Note")
                        }
                    }
                }
            }
            5 -> {
                var nTitle by remember { mutableStateOf("") }
                var nBody by remember { mutableStateOf("") }
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Publish Official Notice", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = nTitle, onValueChange = { nTitle = it }, label = { Text("Notice Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = nBody, onValueChange = { nBody = it }, label = { Text("Notice Details") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (nTitle.isNotBlank() && nBody.isNotBlank()) {
                                    onPublishNotice(nTitle, "", nBody, "")
                                    nTitle = ""; nBody = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Publish Notice")
                        }
                    }
                }
            }
        }
    }
}
