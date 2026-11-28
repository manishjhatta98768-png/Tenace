package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PracticeAttemptEntity
import com.example.data.model.BoardType
import com.example.data.model.PracticeFormat
import com.example.data.model.Subject
import com.example.ui.components.SubjectPillRow
import com.example.ui.viewmodel.PracticeUiState

@Composable
fun PracticeScreen(
    board: BoardType,
    selectedSubject: Subject,
    selectedChapterName: String,
    selectedFormat: PracticeFormat,
    chapterOptions: List<String>,
    recentAttempts: List<PracticeAttemptEntity>,
    uiState: PracticeUiState,
    onSelectSubject: (Subject) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectFormat: (PracticeFormat) -> Unit,
    onStartPractice: () -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onResetToSetup: () -> Unit,
    onAskTutorAboutQuestion: (String, Subject) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        PracticeUiState.Setup -> {
            PracticeSetupView(
                board = board,
                selectedSubject = selectedSubject,
                selectedChapterName = selectedChapterName,
                selectedFormat = selectedFormat,
                chapterOptions = chapterOptions,
                recentAttempts = recentAttempts,
                onSelectSubject = onSelectSubject,
                onSelectChapter = onSelectChapter,
                onSelectFormat = onSelectFormat,
                onStartPractice = onStartPractice,
                modifier = modifier
            )
        }

        PracticeUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Crafting 5 Class 10 ${board.label} PYQs...",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$selectedSubject • $selectedChapterName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        is PracticeUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Could not build practice drill",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onResetToSetup) {
                        Text("Back")
                    }
                    Button(onClick = onStartPractice) {
                        Text("Try Again")
                    }
                }
            }
        }

        is PracticeUiState.ActiveQuiz -> {
            BackHandler { onResetToSetup() }

            if (uiState.isCompleted) {
                PracticeSummaryView(
                    state = uiState,
                    onRetry = onStartPractice,
                    onBackToSetup = onResetToSetup,
                    modifier = modifier
                )
            } else {
                PracticeQuestionView(
                    state = uiState,
                    subject = selectedSubject,
                    onSelectOption = onSelectOption,
                    onNextQuestion = onNextQuestion,
                    onPreviousQuestion = onPreviousQuestion,
                    onExitQuiz = onResetToSetup,
                    onAskTutor = onAskTutorAboutQuestion,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun PracticeSetupView(
    board: BoardType,
    selectedSubject: Subject,
    selectedChapterName: String,
    selectedFormat: PracticeFormat,
    chapterOptions: List<String>,
    recentAttempts: List<PracticeAttemptEntity>,
    onSelectSubject: (Subject) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectFormat: (PracticeFormat) -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "PYQ Practice Drills",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Test yourself on ${board.label} past-year style questions with instant marking scheme solutions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SubjectPillRow(
                selectedSubject = selectedSubject,
                onSelectSubject = onSelectSubject
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Pick Chapter Scope",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chapterOptions.forEachIndexed { idx, chapterName ->
                            val selected = chapterName == selectedChapterName
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectChapter(chapterName) },
                                label = { Text(chapterName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.testTag("practice_chapter_$idx")
                            )
                        }
                    }

                    Text(
                        text = "2. Choose Question Pattern",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PracticeFormat.entries.forEach { format ->
                            val selected = format == selectedFormat
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFormat(format) },
                                label = { Text(format.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("practice_format_${format.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = onStartPractice,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("start_practice_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start 5-Question Board Drill")
                    }
                }
            }
        }

        if (recentAttempts.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Drill Scores",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(recentAttempts.take(5), key = { it.id }) { attempt ->
                val pct = if (attempt.totalQuestions > 0) {
                    (attempt.correctCount * 100) / attempt.totalQuestions
                } else 0
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${attempt.subject} • ${attempt.chapter}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = attempt.formatLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (pct >= 70) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${attempt.correctCount}/${attempt.totalQuestions} ($pct%)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (pct >= 70) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeQuestionView(
    state: PracticeUiState.ActiveQuiz,
    subject: Subject,
    onSelectOption: (Int, Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    onAskTutor: (String, Subject) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = state.practiceSet.questions
    val question = questions[state.currentIndex]
    val selectedOption = state.selectedAnswers[question.id]
    val isRevealed = question.id in state.revealedQuestions

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExitQuiz,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                Text(
                    text = "Question ${state.currentIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = question.pyqTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (state.currentIndex + 1).toFloat() / questions.size.toFloat() },
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Text(
                    text = question.questionText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }

        items(question.options.indices.toList()) { idx ->
            val optionText = question.options[idx]
            val isCorrect = idx == question.correctOptionIndex
            val isSelected = selectedOption == idx

            val containerColor = when {
                !isRevealed -> MaterialTheme.colorScheme.surface
                isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
            val contentColor = when {
                !isRevealed -> MaterialTheme.colorScheme.onSurface
                isCorrect -> MaterialTheme.colorScheme.onTertiaryContainer
                isSelected && !isCorrect -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                color = containerColor,
                shape = RoundedCornerShape(14.dp),
                tonalElevation = if (isRevealed) 0.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isRevealed) {
                        onSelectOption(question.id, idx)
                    }
                    .testTag("quiz_option_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${'A' + idx}.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (isRevealed && isCorrect) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct option",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        if (isRevealed) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Board Marking Solution",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Text(
                            text = question.stepByStepExplanation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Examiner Tip: ${question.markingSchemeTip}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onAskTutor(
                                    "I practiced this Class 10 question (${question.pyqTag}) and want a deeper explanation:\n${question.questionText}\nCorrect Answer: ${question.options.getOrElse(question.correctOptionIndex) { "" }}",
                                    subject
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("ask_tutor_why_button")
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ask Tutor Why / More Examples")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onPreviousQuestion,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Prev")
                }
                Button(
                    onClick = onNextQuestion,
                    enabled = isRevealed,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_next_button")
                ) {
                    Text(if (state.currentIndex == questions.lastIndex) "Finish Drill" else "Next")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun PracticeSummaryView(
    state: PracticeUiState.ActiveQuiz,
    onRetry: () -> Unit,
    onBackToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = state.practiceSet.questions.size
    val correct = state.practiceSet.questions.count { q ->
        state.selectedAnswers[q.id] == q.correctOptionIndex
    }
    val pct = if (total > 0) (correct * 100) / total else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(20.dp)
                    .size(56.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Drill Complete!",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "$correct / $total Correct ($pct%)",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = when {
                pct >= 80 -> "Board-ready mastery! Keep reinforcing 5-mark presentation steps."
                pct >= 60 -> "Solid progress! Review the PYQ pattern traps for the missed questions."
                else -> "Great diagnostic run! Use the AI Tutor to break down the tough steps."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBackToSetup,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Change Topic")
            }
            Button(
                onClick = onRetry,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("New PYQ Set")
            }
        }
    }
}
