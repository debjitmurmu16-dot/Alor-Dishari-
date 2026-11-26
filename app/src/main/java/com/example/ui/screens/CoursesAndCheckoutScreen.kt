package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AdmissionMode
import com.example.data.AdmissionScheduleHelper
import com.example.data.AppLanguage
import com.example.data.CountdownRemaining
import com.example.data.CourseConfig
import com.example.data.CourseOffering
import com.example.data.EnrollmentRecord
import com.example.data.InstitutionCatalog
import com.example.data.InstitutionInfo
import com.example.data.PaymentSubmission
import com.example.data.UserProfile
import com.example.ui.components.AdmissionBadgeStyle
import com.example.ui.components.AdmissionStatusBadge
import com.example.ui.components.ClassVToIxCountdownBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.biText
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.BengaliSansFamily
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun CoursesScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    userProfile: UserProfile?,
    courseOverrides: List<CourseConfig>,
    enrollments: List<EnrollmentRecord>,
    payments: List<PaymentSubmission>,
    onRequireSignIn: () -> Unit,
    onSubmitPayment: (CourseOffering, String, String, String) -> Unit,
    nowMillisOverride: Long? = null
) {
    val context = LocalContext.current
    var selectedForCheckout by remember { mutableStateOf<CourseOffering?>(null) }
    var liveNowMillis by remember { mutableLongStateOf(nowMillisOverride ?: System.currentTimeMillis()) }

    LaunchedEffect(nowMillisOverride) {
        if (nowMillisOverride != null) {
            liveNowMillis = nowMillisOverride
        } else {
            while (true) {
                liveNowMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val effectiveNowMillis = nowMillisOverride ?: liveNowMillis
    val vToIxCountdown = remember(effectiveNowMillis) {
        AdmissionScheduleHelper.getClassVToIxCountdown(effectiveNowMillis)
    }

    val overrideMap = remember(courseOverrides) { courseOverrides.associateBy { it.id } }
    val mergedCourses = remember(overrideMap) {
        InstitutionCatalog.officialCourses.map { base ->
            val ov = overrideMap[base.id]
            if (ov != null && base.admissionMode != AdmissionMode.DIRECT_ENQUIRY) {
                val keepBramhastraOpen = base.id == "class_x_madhyamik_2026_27" && ov.availabilityStatus == "AFTER_TEST_EXAM"
                base.copy(
                    priceInr = if (ov.priceInr > 0L) ov.priceInr else base.priceInr,
                    availabilityStatus = if (keepBramhastraOpen) "OPEN" else ov.availabilityStatus,
                    availabilityNote = if (keepBramhastraOpen) base.availabilityNote else ov.availabilityNote
                )
            } else base
        }
    }

    val hasActiveEligibleBatch = remember(enrollments) {
        enrollments.any { !it.courseId.contains("master") && (it.status == "ACTIVE" || it.status == "COMPLETED") }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("courses_lazy_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = biText(language, "Official Courses & Batches", "অফিসিয়াল কোর্স ও ব্যাচসমূহ"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = BengaliSansFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Teacher: ${InstitutionInfo.TEACHER_NAME} (${InstitutionInfo.TEACHER_QUALIFICATION}) • ${InstitutionInfo.LOCATION}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                ClassVToIxCountdownBanner(
                    language = language,
                    countdown = vToIxCountdown
                )
            }

            items(mergedCourses, key = { it.id }) { course ->
                val myEnrollment = enrollments.firstOrNull { it.courseId == course.id }
                val myPayment = payments.firstOrNull { it.courseId == course.id }
                val isMasterLocked = course.masterCourse && (!isSignedIn || !hasActiveEligibleBatch)

                CourseCatalogueCard(
                    language = language,
                    course = course,
                    countdown = vToIxCountdown,
                    enrollment = myEnrollment,
                    payment = myPayment,
                    isMasterLocked = isMasterLocked,
                    onEnquireClick = {
                        openExternalUrl(context, InstitutionInfo.buildClassXiXiiWhatsAppUrl())
                    },
                    onEnrollClick = {
                        if (!isSignedIn) {
                            onRequireSignIn()
                        } else if (!isMasterLocked && course.availabilityStatus != "CLOSED") {
                            selectedForCheckout = course
                        }
                    }
                )
            }

            if (isSignedIn && payments.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "My Payment History & Receipts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(payments, key = { it.id }) { p ->
                    PaymentHistoryCard(p)
                }
            }
        }
    }

    val checkoutCourse = selectedForCheckout
    if (checkoutCourse != null) {
        UpiCheckoutDialog(
            course = checkoutCourse,
            studentName = userProfile?.fullName?.ifBlank { "Student" } ?: "Student",
            studentCode = userProfile?.studentCode?.ifBlank { "AD-NEW" } ?: "AD-NEW",
            onDismiss = { selectedForCheckout = null },
            onSubmitUtr = { utr ->
                onSubmitPayment(
                    checkoutCourse,
                    userProfile?.fullName?.ifBlank { "Student" } ?: "Student",
                    userProfile?.studentCode?.ifBlank { "AD-NEW" } ?: "AD-NEW",
                    utr
                )
                selectedForCheckout = null
            }
        )
    }
}

@Composable
private fun CourseCatalogueCard(
    language: AppLanguage,
    course: CourseOffering,
    countdown: CountdownRemaining,
    enrollment: EnrollmentRecord?,
    payment: PaymentSubmission?,
    isMasterLocked: Boolean,
    onEnquireClick: () -> Unit,
    onEnrollClick: () -> Unit
) {
    val isBramhastra = course.id == "class_x_madhyamik_2026_27"
    val isDirectEnquiry = course.admissionMode == AdmissionMode.DIRECT_ENQUIRY
    val isScheduledVToIx = course.admissionMode == AdmissionMode.SCHEDULED_DEC_5
    val isScheduledOpen = !isScheduledVToIx || (countdown.isOpen && course.availabilityStatus != "CLOSED")

    val borderColor = when {
        course.masterCourse -> GoldPrimary
        isBramhastra -> SuccessGreen.copy(alpha = 0.7f)
        isDirectEnquiry -> InfoBlue.copy(alpha = 0.6f)
        isScheduledVToIx && !isScheduledOpen -> OrangeAccent.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("course_card_${course.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (course.masterCourse) DeepNavy else MaterialTheme.colorScheme.surface,
            contentColor = if (course.masterCourse) PureWhite else MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = if (course.masterCourse || isBramhastra) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        val headerBgModifier = if (course.masterCourse) {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(DeepNavy, RoyalBlue, DeepNavy)
                )
            )
        } else {
            Modifier
        }

        Column(
            modifier = headerBgModifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top batch/status strip for highlighted cards
            if (isBramhastra || course.masterCourse || isDirectEnquiry) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    if (isBramhastra) {
                        AdmissionStatusBadge(
                            text = "ONGOING • ${course.batchName}",
                            style = AdmissionBadgeStyle.GOLD_SHAKTIMAN
                        )
                        AdmissionStatusBadge(
                            text = "Admissions Open",
                            style = AdmissionBadgeStyle.GREEN_OPEN
                        )
                    } else if (course.masterCourse) {
                        AdmissionStatusBadge(
                            text = "FLAGSHIP IDENTITY • SHAKTIMAN COURSE",
                            style = AdmissionBadgeStyle.GOLD_SHAKTIMAN
                        )
                    } else if (isDirectEnquiry) {
                        AdmissionStatusBadge(
                            text = "Direct Enquiry",
                            style = AdmissionBadgeStyle.BLUE_DIRECT_ENQUIRY
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (course.masterCourse) {
                            Icon(
                                Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        } else if (isBramhastra) {
                            Icon(
                                Icons.Default.Bolt,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (language == AppLanguage.BN) course.titleBn else course.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = BengaliSansFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${course.classLevel} • Session ${course.session} • ${course.learningMode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (course.masterCourse) GoldSoft else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isDirectEnquiry) {
                    Surface(
                        color = if (course.masterCourse) GoldPrimary else DeepNavy,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "₹${course.priceInr}",
                            color = if (course.masterCourse) DeepNavy else GoldPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Surface(
                        color = InfoBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Enquiry Only",
                            color = InfoBlue,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = biText(language, course.description, course.descriptionBn),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = BengaliSansFamily
            )

            // Scheduled Class V-IX Announcement & Countdown
            if (isScheduledVToIx && !isScheduledOpen) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = OrangeContainer.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = biText(
                                language,
                                AdmissionScheduleHelper.CLASS_V_TO_IX_ANNOUNCEMENT,
                                AdmissionScheduleHelper.CLASS_V_TO_IX_ANNOUNCEMENT_BN
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = BengaliSansFamily,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = OrangeAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Countdown: ${countdown.formatted()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrangeAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (badgeText, badgeStyle) = when {
                    enrollment != null -> "Enrollment: ${enrollment.status}" to (
                        if (enrollment.status == "ACTIVE") AdmissionBadgeStyle.GREEN_OPEN else AdmissionBadgeStyle.NEUTRAL_WARNING
                    )
                    payment != null -> "Payment: ${payment.status}" to (
                        if (payment.status == "VERIFIED") AdmissionBadgeStyle.GREEN_OPEN else AdmissionBadgeStyle.NEUTRAL_WARNING
                    )
                    isDirectEnquiry -> "Direct Enquiry" to AdmissionBadgeStyle.BLUE_DIRECT_ENQUIRY
                    isScheduledVToIx && !isScheduledOpen -> "Coming Soon" to AdmissionBadgeStyle.ORANGE_COMING_SOON
                    isScheduledVToIx && isScheduledOpen -> "Admissions Open" to AdmissionBadgeStyle.GREEN_OPEN
                    course.masterCourse && isMasterLocked -> "Requires Active Batch" to AdmissionBadgeStyle.NEUTRAL_WARNING
                    course.masterCourse -> "Unlocked for ₹1" to AdmissionBadgeStyle.GOLD_SHAKTIMAN
                    course.availabilityStatus == "CLOSED" -> "Admissions Closed" to AdmissionBadgeStyle.ERROR_CLOSED
                    else -> "Admissions Open" to AdmissionBadgeStyle.GREEN_OPEN
                }

                AdmissionStatusBadge(
                    text = badgeText,
                    style = badgeStyle,
                    modifier = Modifier.testTag("status_badge_${course.id}")
                )

                when {
                    enrollment?.status == "ACTIVE" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Enrolled", fontWeight = FontWeight.Bold)
                        }
                    }
                    isDirectEnquiry -> {
                        Button(
                            onClick = onEnquireClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InfoBlue,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier.testTag("enquire_btn_${course.id}")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enquire Now", fontWeight = FontWeight.Bold)
                        }
                    }
                    isScheduledVToIx && !isScheduledOpen -> {
                        // Before 5 December 2026: admission/payment button is hidden & disabled
                        Text(
                            text = "Opens 5 Dec 2026",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrangeAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("coming_soon_note_${course.id}")
                        )
                    }
                    else -> {
                        Button(
                            onClick = onEnrollClick,
                            enabled = !isMasterLocked && course.availabilityStatus != "CLOSED",
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    course.masterCourse -> GoldPrimary
                                    isBramhastra -> SuccessGreen
                                    else -> DeepNavy
                                },
                                contentColor = if (course.masterCourse) DeepNavy else PureWhite
                            ),
                            modifier = Modifier.testTag("enroll_btn_${course.id}")
                        ) {
                            if (isMasterLocked) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Locked")
                            } else {
                                Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(course.ctaLabel, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpiCheckoutDialog(
    course: CourseOffering,
    studentName: String,
    studentCode: String,
    onDismiss: () -> Unit,
    onSubmitUtr: (String) -> Unit
) {
    val context = LocalContext.current
    var utrReference by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Secure UPI Admission Checkout",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = InstitutionInfo.INSTITUTION_NAME,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Student: $studentName ($studentCode)", style = MaterialTheme.typography.bodySmall)
                        Text("Course: ${course.title} (${course.session})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Total Payable: ₹${course.priceInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Official UPI ID:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = InstitutionInfo.UPI_ID,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Alor Dishari UPI", InstitutionInfo.UPI_ID))
                            Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_upi_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val upiUri = "upi://pay?pa=${InstitutionInfo.UPI_ID}&pn=Jamtora%20Alor%20Dishari&am=${course.priceInr}&cu=INR&tn=${course.id}"
                        openExternalUrl(context, upiUri)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open UPI App to Pay ₹${course.priceInr}")
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pay ₹${course.priceInr} to ${InstitutionInfo.UPI_ID}, then enter your 12-digit UTR / Transaction Reference below. Never share your UPI PIN or OTP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = utrReference,
                    onValueChange = {
                        utrReference = it
                        validationError = null
                    },
                    label = { Text("UPI UTR / Reference Number") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("utr_input_field")
                )
                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (utrReference.trim().length < 6) {
                                validationError = "Enter at least 6 characters for UTR reference."
                            } else {
                                onSubmitUtr(utrReference.trim())
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_utr_button")
                    ) {
                        Text("Submit Payment")
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentHistoryCard(payment: PaymentSubmission) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(payment.courseTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                StatusPill(
                    text = payment.status,
                    positive = payment.status == "VERIFIED",
                    warning = payment.status == "PENDING"
                )
            }
            Text("Session: ${payment.session} • Amount: ₹${payment.amountInr}", style = MaterialTheme.typography.bodySmall)
            Text("UTR: ${payment.utrReference} • UPI: ${payment.upiIdUsed}", style = MaterialTheme.typography.bodySmall)
            if (!payment.receiptNumber.isNullOrBlank()) {
                Text("Receipt No: ${payment.receiptNumber} (Verified ₹${payment.verifiedAmountInr})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            if (!payment.rejectionReason.isNullOrBlank()) {
                Text("Reason: ${payment.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
