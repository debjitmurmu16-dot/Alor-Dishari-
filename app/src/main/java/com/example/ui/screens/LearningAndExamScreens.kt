package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AiUiState
import com.example.data.AppLanguage
import com.example.data.InstitutionCatalog
import com.example.data.PracticeQuestion
import com.example.data.StudyMaterial
import com.example.data.TestAttempt
import com.example.ui.components.StatusPill
import com.example.ui.components.biText
import com.example.ui.theme.BengaliSansFamily
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun LearnScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    approvedMaterials: List<StudyMaterial>,
    aiState: AiUiState,
    openAiInitially: Boolean,
    onClearOpenAiFlag: () -> Unit,
    onRequireSignIn: () -> Unit,
    onAskAi: (String, AppLanguage) -> Unit
) {
    var selectedSection by remember { mutableStateOf("PROSE") }
    var selectedClassFilter by remember { mutableStateOf("Class X") }
    var showAiDialog by remember { mutableStateOf(openAiInitially) }

    LaunchedEffect(openAiInitially) {
        if (openAiInitially) {
            showAiDialog = true
            onClearOpenAiFlag()
        }
    }

    val classOptions = listOf("Class V", "Class VI", "Class VII", "Class VIII", "Class IX", "Class X", "Class XI", "Class XII")
    val filteredMaterials = remember(approvedMaterials, selectedClassFilter) {
        approvedMaterials.filter { it.classLevel == selectedClassFilter || selectedClassFilter == "Class X" }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = biText(language, "Madhyamik 2027 & Bilingual LMS", "মাধ্যমিক ২০২৭ ও দ্বিভাষিক শিক্ষা কেন্দ্র"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = BengaliSansFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Source: Teacher Syllabus (2026–27) • Pending teacher confirmation before official board publication.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ALOR AI Banner
            item {
                Card(
                    onClick = {
                        if (!isSignedIn) onRequireSignIn() else showAiDialog = true
                    },
                    colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = PureWhite),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GoldPrimary),
                    modifier = Modifier.testTag("open_ai_assistant_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "ALOR AI Assistant",
                            tint = GoldPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ALOR AI LEARNING ASSISTANT",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(
                                    language,
                                    "Ask English grammar, vocabulary, science & math doubts anytime",
                                    "ইংরেজি গ্রামার, শব্দার্থ ও বিজ্ঞানের যেকোনো প্রশ্ন বাংলা বা ইংরেজিতে জিজ্ঞাসা করো"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = BengaliSansFamily,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Class Selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    classOptions.forEach { cls ->
                        FilterChip(
                            selected = selectedClassFilter == cls,
                            onClick = { selectedClassFilter = cls },
                            label = { Text(cls) }
                        )
                    }
                }
            }

            // Syllabus Category Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstitutionCatalog.madhyamikSyllabus.forEach { sec ->
                        FilterChip(
                            selected = selectedSection == sec.category,
                            onClick = { selectedSection = sec.category },
                            label = {
                                Text(
                                    if (language == AppLanguage.BN) sec.categoryBn else sec.category,
                                    fontFamily = BengaliSansFamily
                                )
                            }
                        )
                    }
                }
            }

            val currentSyllabusSection = InstitutionCatalog.madhyamikSyllabus
                .firstOrNull { it.category == selectedSection }
                ?: InstitutionCatalog.madhyamikSyllabus.first()

            items(currentSyllabusSection.items) { topic ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (language == AppLanguage.BN) topic.titleBn else topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = BengaliSansFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = biText(language, topic.summaryEn, topic.summaryBn),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = BengaliSansFamily
                        )
                        if (topic.subtopics.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            topic.subtopics.forEach { sub ->
                                Text(
                                    text = "  • $sub",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Key Vocabulary: ${topic.vocabulary}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = BengaliSansFamily,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            if (isSignedIn && filteredMaterials.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Teacher-Approved Notes & Materials ($selectedClassFilter)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(filteredMaterials, key = { it.id }) { mat ->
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
                                Text(
                                    text = if (language == AppLanguage.BN && mat.titleBn.isNotBlank()) mat.titleBn else mat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = BengaliSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill("Approved", positive = true)
                            }
                            Text("${mat.chapter} • ${mat.materialType}", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = biText(language, mat.contentEn, mat.contentBn.ifBlank { mat.contentEn }),
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = BengaliSansFamily
                            )
                            if (mat.vocabularyNote.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Vocabulary: ${mat.vocabularyNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = BengaliSansFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else if (!isSignedIn) {
                item {
                    OutlinedButton(
                        onClick = onRequireSignIn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign in with Google to access Teacher-Uploaded Notes & ALOR AI")
                    }
                }
            }
        }
    }

    if (showAiDialog) {
        AlorAiDialog(
            language = language,
            aiState = aiState,
            onDismiss = { showAiDialog = false },
            onSend = { query -> onAskAi(query, language) }
        )
    }
}

@Composable
private fun AlorAiDialog(
    language: AppLanguage,
    aiState: AiUiState,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ALOR AI Assistant",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = biText(
                        language,
                        "Ask in English or Bengali (e.g. 'Explain Voice Change with 3 examples').",
                        "ইংরেজি বা বাংলায় যেকোনো পড়াশোনার প্রশ্ন লেখো।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = BengaliSansFamily
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Your Doubt / Question") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_prompt_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onSend(query) },
                    enabled = query.isNotBlank() && aiState !is AiUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_send_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ask ALOR AI")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    LazyColumn(modifier = Modifier.padding(12.dp)) {
                        item {
                            when (aiState) {
                                AiUiState.Idle -> Text(
                                    "Ready to help with English grammar, prose/poem meaning, and foundation doubts.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                AiUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Thinking...", style = MaterialTheme.typography.bodySmall)
                                }
                                is AiUiState.Streaming -> Text(
                                    aiState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = BengaliSansFamily
                                )
                                is AiUiState.Success -> Text(
                                    aiState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = BengaliSansFamily
                                )
                                is AiUiState.Error -> Text(
                                    aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun TestEngineScreen(
    language: AppLanguage,
    isSignedIn: Boolean,
    pastAttempts: List<TestAttempt>,
    onRequireSignIn: () -> Unit,
    onSaveAttempt: (String, String, Int, Int, Int, Int, Int, Int, Int) -> Unit
) {
    val testTitles = remember { InstitutionCatalog.practiceTests.keys.toList() }
    var selectedTestTitle by remember { mutableStateOf(testTitles.first()) }
    val questions: List<PracticeQuestion> = remember(selectedTestTitle) {
        InstitutionCatalog.practiceTests[selectedTestTitle].orEmpty()
    }

    var currentIndex by remember(selectedTestTitle) { mutableIntStateOf(0) }
    val selectedAnswers = remember(selectedTestTitle) { mutableStateMapOf<Int, Int>() }
    val markedForReview = remember(selectedTestTitle) { mutableStateMapOf<Int, Boolean>() }
    var submitted by remember(selectedTestTitle) { mutableStateOf(false) }
    var elapsedSeconds by remember(selectedTestTitle) { mutableIntStateOf(0) }

    LaunchedEffect(selectedTestTitle, submitted) {
        if (!submitted) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = biText(language, "Smart Examination System", "স্মার্ট পরীক্ষা কেন্দ্র"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = BengaliSansFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Marking Scheme: +4 Correct • -1 Incorrect • 0 Unanswered (Answers hidden until submission)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    testTitles.forEach { title ->
                        FilterChip(
                            selected = selectedTestTitle == title,
                            onClick = { selectedTestTitle = title },
                            label = { Text(title) }
                        )
                    }
                }
            }

            item {
                Surface(
                    color = DeepNavy,
                    contentColor = PureWhite,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Time: ${elapsedSeconds / 60}m ${elapsedSeconds % 60}s", fontWeight = FontWeight.Bold)
                        }
                        Text("Q ${currentIndex + 1} / ${questions.size}", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Question Navigator Pills
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    questions.indices.forEach { idx ->
                        val isMarked = markedForReview[idx] == true
                        val isAnswered = selectedAnswers.containsKey(idx)
                        FilterChip(
                            selected = idx == currentIndex,
                            onClick = { currentIndex = idx },
                            label = {
                                Text(
                                    text = "${idx + 1}${if (isMarked) "*" else if (isAnswered) "✓" else ""}"
                                )
                            }
                        )
                    }
                }
            }

            if (!submitted && questions.isNotEmpty()) {
                val q = questions[currentIndex]
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            StatusPill(q.category, positive = true)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = biText(language, q.promptEn, q.promptBn),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = BengaliSansFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            q.options.forEachIndexed { optIdx, optionText ->
                                val selected = selectedAnswers[currentIndex] == optIdx
                                Surface(
                                    onClick = { selectedAnswers[currentIndex] = optIdx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selectedAnswers[currentIndex] = optIdx }
                                        )
                                        Text(optionText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val cur = markedForReview[currentIndex] == true
                                        markedForReview[currentIndex] = !cur
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (markedForReview[currentIndex] == true) "Unmark" else "Mark Review")
                                }
                                Button(
                                    onClick = {
                                        if (currentIndex < questions.lastIndex) {
                                            currentIndex++
                                        }
                                    },
                                    enabled = currentIndex < questions.lastIndex,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Next Question")
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    submitted = true
                                    var correct = 0
                                    var wrong = 0
                                    var unans = 0
                                    questions.forEachIndexed { idx, item ->
                                        val ans = selectedAnswers[idx]
                                        if (ans == null) unans++
                                        else if (ans == item.correctIndex) correct++
                                        else wrong++
                                    }
                                    val score = correct * 4 - wrong
                                    val accuracy = if (questions.isNotEmpty()) (correct * 100) / questions.size else 0
                                    if (isSignedIn) {
                                        onSaveAttempt(
                                            selectedTestTitle,
                                            "Practice",
                                            questions.size,
                                            correct,
                                            wrong,
                                            unans,
                                            score,
                                            accuracy,
                                            elapsedSeconds
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = PureWhite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_test_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Assessment", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (submitted) {
                val correct = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                val wrong = questions.indices.count { selectedAnswers[it] != null && selectedAnswers[it] != questions[it].correctIndex }
                val unans = questions.size - correct - wrong
                val score = correct * 4 - wrong
                val accuracy = if (questions.isNotEmpty()) (correct * 100) / questions.size else 0

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = PureWhite),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, GoldPrimary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Assessment Summary", style = MaterialTheme.typography.titleLarge, color = GoldPrimary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Total Score: $score / ${questions.size * 4}", style = MaterialTheme.typography.titleMedium)
                            Text("Correct (+4): $correct  •  Incorrect (-1): $wrong  •  Unanswered: $unans")
                            Text("Accuracy: $accuracy%  •  Time Taken: ${elapsedSeconds}s")
                            Spacer(modifier = Modifier.height(10.dp))
                            if (!isSignedIn) {
                                OutlinedButton(onClick = onRequireSignIn) {
                                    Text("Sign in with Google to save future test attempts", color = PureWhite)
                                }
                            }
                            Button(
                                onClick = {
                                    selectedAnswers.clear()
                                    markedForReview.clear()
                                    currentIndex = 0
                                    elapsedSeconds = 0
                                    submitted = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavy)
                            ) {
                                Text("Retake Test", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                items(questions.indices.toList()) { idx ->
                    val q = questions[idx]
                    val chosen = selectedAnswers[idx]
                    val isRight = chosen == q.correctIndex
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Question ${idx + 1}", fontWeight = FontWeight.Bold)
                                StatusPill(
                                    text = if (chosen == null) "Unanswered (0)" else if (isRight) "Correct (+4)" else "Incorrect (-1)",
                                    positive = isRight,
                                    warning = chosen == null
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(q.promptEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Correct Answer: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = biText(language, q.explanationEn, q.explanationBn),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = BengaliSansFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isSignedIn && pastAttempts.isNotEmpty()) {
                item {
                    Text("Saved Test History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(pastAttempts.take(5), key = { it.id }) { att ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(att.testTitle, fontWeight = FontWeight.Bold)
                                Text("Score: ${att.score} • Accuracy: ${att.accuracyPercent}%", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusPill("${att.correctCount}/${att.totalQuestions}", positive = true)
                        }
                    }
                }
            }
        }
    }
}
