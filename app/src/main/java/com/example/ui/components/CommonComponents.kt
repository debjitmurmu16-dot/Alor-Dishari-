package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppLanguage
import com.example.data.InstitutionInfo
import com.example.data.onGoogleSignInClicked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.Brush
import com.example.data.AdmissionScheduleHelper
import com.example.data.CountdownRemaining
import com.example.ui.theme.BengaliSansFamily
import com.example.ui.theme.BrightRoyalBlue
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

fun biText(language: AppLanguage, en: String, bn: String): String = when (language) {
    AppLanguage.EN -> en
    AppLanguage.BN -> bn
    AppLanguage.BILINGUAL -> "$en\n$bn"
}

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

fun dialPhone(context: Context, phone: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
    }
}

@Composable
fun AlorDishariTopBar(
    language: AppLanguage,
    isDark: Boolean,
    isSignedIn: Boolean,
    userDisplayName: String?,
    onCycleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onProfileClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    Surface(
        color = DeepNavy,
        contentColor = PureWhite,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onHomeClick)
                    .minimumInteractiveComponentSize()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_institution_seal),
                    contentDescription = "Alor Dishari Seal",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = InstitutionInfo.BRAND_NAME,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Jamtora, Kamalpur",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onCycleLanguage,
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalBlue,
                    modifier = Modifier.testTag("language_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Switch Language",
                            tint = GoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.EN -> "EN"
                                AppLanguage.BN -> "বাংলা"
                                AppLanguage.BILINGUAL -> "EN+বাং"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = BengaliSansFamily,
                            color = PureWhite
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = GoldSoft
                    )
                }

                if (isSignedIn) {
                    Surface(
                        onClick = onProfileClick,
                        shape = RoundedCornerShape(20.dp),
                        color = GoldPrimary,
                        modifier = Modifier.testTag("signed_in_profile_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Student Profile",
                                tint = DeepNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = userDisplayName?.split(" ")?.firstOrNull() ?: "Portal",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    TextButton(
                        onClick = onLoginClick,
                        modifier = Modifier.testTag("top_login_button")
                    ) {
                        Text("Login", color = PureWhite, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onRegisterClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = DeepNavy
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("top_register_button")
                    ) {
                        Text("Register", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    label: String = "Sign in with Google",
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = DeepNavy,
            contentColor = PureWhite
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_signin_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = GoldPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.Login,
                contentDescription = null,
                tint = GoldPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AuthPromptDialog(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_institution_seal),
                    contentDescription = "Alor Dishari Seal",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                GoogleSignInButton(
                    label = "Continue with Google",
                    onAuthSuccess = {
                        errorMsg = null
                        onAuthSuccess()
                    },
                    onAuthError = { errorMsg = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Public Home")
                }
            }
        }
    }
}

@Composable
fun StatusPill(text: String, positive: Boolean = true, warning: Boolean = false) {
    val bg = when {
        warning -> WarningContainer
        positive -> SuccessContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val fg = when {
        warning -> WarningAmber
        positive -> SuccessGreen
        else -> MaterialTheme.colorScheme.error
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f))
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

enum class AdmissionBadgeStyle {
    GREEN_OPEN,
    BLUE_DIRECT_ENQUIRY,
    ORANGE_COMING_SOON,
    GOLD_SHAKTIMAN,
    NEUTRAL_WARNING,
    ERROR_CLOSED
}

@Composable
fun AdmissionStatusBadge(
    text: String,
    style: AdmissionBadgeStyle,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (style) {
        AdmissionBadgeStyle.GREEN_OPEN -> Triple(SuccessContainer, SuccessGreen, SuccessGreen.copy(alpha = 0.45f))
        AdmissionBadgeStyle.BLUE_DIRECT_ENQUIRY -> Triple(InfoContainer, InfoBlue, InfoBlue.copy(alpha = 0.45f))
        AdmissionBadgeStyle.ORANGE_COMING_SOON -> Triple(OrangeContainer, OrangeAccent, OrangeAccent.copy(alpha = 0.45f))
        AdmissionBadgeStyle.GOLD_SHAKTIMAN -> Triple(GoldPrimary, DeepNavy, GoldSoft)
        AdmissionBadgeStyle.NEUTRAL_WARNING -> Triple(WarningContainer, WarningAmber, WarningAmber.copy(alpha = 0.4f))
        AdmissionBadgeStyle.ERROR_CLOSED -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        )
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun ClassVToIxCountdownBanner(
    language: AppLanguage,
    countdown: CountdownRemaining,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (countdown.isOpen) SuccessGreen.copy(alpha = 0.5f) else OrangeAccent.copy(alpha = 0.55f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (countdown.isOpen) SuccessContainer.copy(alpha = 0.7f) else OrangeContainer.copy(alpha = 0.75f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = if (countdown.isOpen) SuccessGreen else OrangeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Classes V–IX Admission Schedule",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                }
                AdmissionStatusBadge(
                    text = if (countdown.isOpen) "Admissions Open" else "Coming Soon",
                    style = if (countdown.isOpen) AdmissionBadgeStyle.GREEN_OPEN else AdmissionBadgeStyle.ORANGE_COMING_SOON
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = biText(
                    language,
                    AdmissionScheduleHelper.CLASS_V_TO_IX_ANNOUNCEMENT,
                    AdmissionScheduleHelper.CLASS_V_TO_IX_ANNOUNCEMENT_BN
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = BengaliSansFamily,
                fontWeight = FontWeight.SemiBold,
                color = DeepNavy
            )
            if (!countdown.isOpen) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Opens in (Asia/Kolkata):",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldSoft
                        )
                        Text(
                            text = countdown.formatted(),
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("class_v_ix_countdown_text")
                        )
                    }
                }
            }
        }
    }
}

