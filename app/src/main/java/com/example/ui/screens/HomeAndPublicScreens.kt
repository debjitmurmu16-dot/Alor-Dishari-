package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdmissionMode
import com.example.data.AdmissionScheduleHelper
import com.example.data.AppLanguage
import com.example.data.InstitutionCatalog
import com.example.data.InstitutionInfo
import com.example.data.NoticeRecord
import com.example.ui.components.AdmissionBadgeStyle
import com.example.ui.components.AdmissionStatusBadge
import com.example.ui.components.ClassVToIxCountdownBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.biText
import com.example.ui.components.dialPhone
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.BengaliSansFamily
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

enum class HomeSubSection(val label: String) {
    OVERVIEW("Home"),
    ABOUT("About"),
    CONTACT("Contact")
}

@Composable
fun HomeScreen(
    language: AppLanguage,
    notices: List<NoticeRecord>,
    onExploreCourses: () -> Unit,
    onOpenMadhyamik: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val context = LocalContext.current
    var subSection by remember { mutableStateOf(HomeSubSection.OVERVIEW) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val vToIxCountdown = remember(nowMillis) {
        AdmissionScheduleHelper.getClassVToIxCountdown(nowMillis)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Public website-style horizontal section navigation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = subSection == HomeSubSection.OVERVIEW,
                        onClick = { subSection = HomeSubSection.OVERVIEW },
                        label = { Text("Home") },
                        modifier = Modifier.testTag("nav_chip_home")
                    )
                    FilterChip(
                        selected = subSection == HomeSubSection.ABOUT,
                        onClick = { subSection = HomeSubSection.ABOUT },
                        label = { Text("About") },
                        modifier = Modifier.testTag("nav_chip_about")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onExploreCourses,
                        label = { Text("Courses") },
                        modifier = Modifier.testTag("nav_chip_courses")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenMadhyamik,
                        label = { Text("Madhyamik 2027") },
                        modifier = Modifier.testTag("nav_chip_madhyamik")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenCertificates,
                        label = { Text("E-Certificates") },
                        modifier = Modifier.testTag("nav_chip_certificates")
                    )
                    FilterChip(
                        selected = subSection == HomeSubSection.CONTACT,
                        onClick = { subSection = HomeSubSection.CONTACT },
                        label = { Text("Contact") },
                        modifier = Modifier.testTag("nav_chip_contact")
                    )
                }
            }

            when (subSection) {
                HomeSubSection.ABOUT -> {
                    item { AboutInstitutionSection(language) }
                    item { TeacherProfileCard(language) }
                    item { ContactAndMapCard(language) }
                }
                HomeSubSection.CONTACT -> {
                    item { ContactAndMapCard(language) }
                    item { TeacherProfileCard(language) }
                }
                HomeSubSection.OVERVIEW -> {
                    item {
                        // Premium Hero Card
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_banner),
                                    contentDescription = "Alor Dishari Campus Banner",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    DeepNavy.copy(alpha = 0.72f),
                                                    DeepNavy.copy(alpha = 0.92f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Surface(
                                        color = GoldPrimary.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, GoldPrimary)
                                    ) {
                                        Text(
                                            text = "CLASSES V–XII  •  ONLINE & OFFLINE",
                                            color = GoldSoft,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = InstitutionInfo.INSTITUTION_NAME,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (language != AppLanguage.EN) {
                                        Text(
                                            text = InstitutionInfo.INSTITUTION_NAME_BN,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = BengaliSansFamily,
                                            color = GoldSoft
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = biText(
                                            language,
                                            InstitutionInfo.TAGLINE,
                                            InstitutionInfo.TAGLINE_BN
                                        ),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontFamily = BengaliSansFamily,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${InstitutionInfo.TEACHER_NAME}, ${InstitutionInfo.TEACHER_QUALIFICATION} • ${InstitutionInfo.LOCATION}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PureWhite.copy(alpha = 0.9f)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = onExploreCourses,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GoldPrimary,
                                                contentColor = DeepNavy
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("hero_explore_courses_btn")
                                        ) {
                                            Text("Explore Courses", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { openExternalUrl(context, InstitutionInfo.WHATSAPP_URL) },
                                            border = BorderStroke(1.dp, GoldSoft),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("hero_admission_enquiry_btn")
                                        ) {
                                            Text("Admission Enquiry")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Notices & Daily Motivation
                    item {
                        val quote = InstitutionCatalog.motivationalQuotes.first()
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "DAILY MOTIVATION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = quote.en,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = quote.bn,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = BengaliSansFamily
                                )
                                Text(
                                    text = quote.hi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (notices.isNotEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Latest Announcements",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    notices.take(3).forEach { notice ->
                                        Text(
                                            text = "• ${notice.title}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = notice.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Teacher Profile
                    item { TeacherProfileCard(language) }

                    // Class V-IX Scheduled Admission Countdown Banner
                    item {
                        ClassVToIxCountdownBanner(
                            language = language,
                            countdown = vToIxCountdown
                        )
                    }

                    // Featured Course Catalogue Preview
                    item {
                        SectionHeading(
                            title = biText(language, "Official Courses (2026–28)", "অফিসিয়াল কোর্সসমূহ (২০২৬–২৮)"),
                            actionLabel = "View All",
                            onAction = onExploreCourses
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InstitutionCatalog.officialCourses
                                .filter {
                                    it.id == "class_x_madhyamik_2026_27" ||
                                        it.id == "class_xi_xii_english_batch" ||
                                        it.id == "class_ix_2027_28" ||
                                        it.id == "alor_dishari_master_course"
                                }
                                .forEach { course ->
                                    val isDirect = course.admissionMode == AdmissionMode.DIRECT_ENQUIRY
                                    val isScheduled = course.admissionMode == AdmissionMode.SCHEDULED_DEC_5
                                    val (badgeText, badgeStyle) = when {
                                        isDirect -> "Direct Enquiry" to AdmissionBadgeStyle.BLUE_DIRECT_ENQUIRY
                                        isScheduled && !vToIxCountdown.isOpen -> "Coming Soon" to AdmissionBadgeStyle.ORANGE_COMING_SOON
                                        course.masterCourse -> "SHAKTIMAN COURSE" to AdmissionBadgeStyle.GOLD_SHAKTIMAN
                                        else -> "Admissions Open" to AdmissionBadgeStyle.GREEN_OPEN
                                    }
                                    Card(
                                        onClick = {
                                            if (isDirect) openExternalUrl(context, InstitutionInfo.buildClassXiXiiWhatsAppUrl())
                                            else onExploreCourses()
                                        },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (course.masterCourse) DeepNavy else MaterialTheme.colorScheme.surface,
                                            contentColor = if (course.masterCourse) PureWhite else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (course.masterCourse) GoldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (language == AppLanguage.BN) course.titleBn else course.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontFamily = BengaliSansFamily,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${course.classLevel} • Session ${course.session}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (course.masterCourse) GoldSoft else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                if (!isDirect) {
                                                    Surface(
                                                        color = if (course.masterCourse) GoldPrimary else DeepNavy,
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Text(
                                                            text = "₹${course.priceInr}",
                                                            color = if (course.masterCourse) DeepNavy else GoldPrimary,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                } else {
                                                    AdmissionStatusBadge(text = "Enquire Now", style = AdmissionBadgeStyle.BLUE_DIRECT_ENQUIRY)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                AdmissionStatusBadge(text = badgeText, style = badgeStyle)
                                                if (course.batchStatus.isNotBlank() && !isDirect && !course.masterCourse) {
                                                    AdmissionStatusBadge(text = course.batchStatus, style = AdmissionBadgeStyle.GOLD_SHAKTIMAN)
                                                }
                                            }
                                        }
                                    }
                                }
                        }
                    }

                    // Special Features Grid
                    item {
                        Text(
                            text = biText(language, "Learning Ecosystem", "শিক্ষা ব্যবস্থা"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = BengaliSansFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FeatureActionCard(
                                icon = Icons.Default.MenuBook,
                                title = "Madhyamik 2027 English Master Prep",
                                subtitle = "Prose, Poem, Grammar & Writing Skills with English + Bengali explanations",
                                badge = "Syllabus 2026–27",
                                onClick = onOpenMadhyamik,
                                testTag = "card_madhyamik_prep"
                            )
                            FeatureActionCard(
                                icon = Icons.Default.WorkspacePremium,
                                title = "SHAKTIMAN COURSE (₹1)",
                                subtitle = "Premium flagship add-on unlocked after any eligible active batch purchase",
                                badge = "₹1 Flagship",
                                onClick = onExploreCourses,
                                testTag = "card_master_course"
                            )
                            FeatureActionCard(
                                icon = Icons.Default.Verified,
                                title = "Digital E-Certificate & QR Verification",
                                subtitle = "Printable A4 landscape certificates with institutional seal & QR check",
                                badge = "Verified",
                                onClick = onOpenCertificates,
                                testTag = "card_certificates"
                            )
                            FeatureActionCard(
                                icon = Icons.Default.AutoAwesome,
                                title = "ALOR AI Learning Assistant",
                                subtitle = "Ask English grammar, vocabulary & science doubts in Bengali or English",
                                badge = "Gemini AI",
                                onClick = onOpenAiAssistant,
                                testTag = "card_ai_assistant"
                            )
                            FeatureActionCard(
                                icon = Icons.Default.School,
                                title = "Student & Teacher Portal",
                                subtitle = "Dashboard, Attendance, Fee Receipts, Tests & Bhajahari Gorai Admin Panel",
                                badge = "Portal",
                                onClick = onOpenDashboard,
                                testTag = "card_portal"
                            )
                        }
                    }

                    // Bilingual & Online/Offline Inclusions
                    item { AboutInstitutionSection(language) }

                    // Contact & Google Maps Footer
                    item { ContactAndMapCard(language) }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = BengaliSansFamily,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(onClick = onAction) {
            Text(actionLabel)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun TeacherProfileCard(language: AppLanguage) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_institution_seal),
                contentDescription = "Teacher Profile Emblem",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                StatusPill("OFFICIAL FACULTY", positive = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = InstitutionInfo.TEACHER_NAME,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${InstitutionInfo.TEACHER_QUALIFICATION} • ${InstitutionInfo.TEACHING_SUBJECT}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = biText(
                        language,
                        "Location: ${InstitutionInfo.LOCATION}",
                        "ঠিকানা: ${InstitutionInfo.LOCATION_BN}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = BengaliSansFamily
                )
            }
        }
    }
}

@Composable
fun AboutInstitutionSection(language: AppLanguage) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = biText(
                    language,
                    "About ${InstitutionInfo.INSTITUTION_NAME}",
                    "${InstitutionInfo.INSTITUTION_NAME_BN} সম্পর্কে"
                ),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = BengaliSansFamily,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = biText(
                    language,
                    "Dedicated English tuition for Classes V–XII in Jamtora, Kamalpur, offering both classroom and online support with bilingual English + Bengali clarity, handwritten notes, chapter tests, and mock exams.",
                    "জামতোড়া, কমলপুরে পঞ্চম থেকে দ্বাদশ শ্রেণির ইংরেজি শিক্ষার বিশ্বস্ত প্রতিষ্ঠান। বাংলা ও ইংরেজি উভয় ভাষায় সহজ ব্যাখ্যা, হাতে লেখা নোটস এবং নিয়মিত মক টেস্টের ব্যবস্থা।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = BengaliSansFamily
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Course Inclusions:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            val list = if (language == AppLanguage.BN) {
                InstitutionCatalog.courseInclusionsBn
            } else {
                InstitutionCatalog.courseInclusionsEn
            }
            list.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { item ->
                        Text(
                            text = "✓ $item",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = BengaliSansFamily,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactAndMapCard(language: AppLanguage) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = PureWhite),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = InstitutionInfo.INSTITUTION_NAME,
                style = MaterialTheme.typography.titleMedium,
                color = GoldPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${InstitutionInfo.LOCATION} • ${InstitutionInfo.TAGLINE}",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { dialPhone(context, InstitutionInfo.PHONE_PRIMARY) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavy),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_primary_btn")
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(InstitutionInfo.PHONE_PRIMARY, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { dialPhone(context, InstitutionInfo.PHONE_SECONDARY) },
                    border = BorderStroke(1.dp, GoldSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_secondary_btn")
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(InstitutionInfo.PHONE_SECONDARY, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { openExternalUrl(context, InstitutionInfo.WHATSAPP_URL) },
                    border = BorderStroke(1.dp, GoldSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("whatsapp_enquiry_btn")
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                OutlinedButton(
                    onClick = { openExternalUrl(context, InstitutionInfo.MAPS_URL) },
                    border = BorderStroke(1.dp, GoldSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("google_maps_btn")
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Google Maps")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = biText(
                    language,
                    "Official UPI ID: ${InstitutionInfo.UPI_ID} • Institutional mark only (not government-affiliated).",
                    "অফিসিয়াল UPI ID: ${InstitutionInfo.UPI_ID}"
                ),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = BengaliSansFamily,
                color = PureWhite.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun FeatureActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = RoyalBlue.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.tertiary)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPill(badge, positive = true)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
