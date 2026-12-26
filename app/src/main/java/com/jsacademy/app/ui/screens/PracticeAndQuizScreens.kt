package com.jsacademy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeCategory
import com.jsacademy.app.domain.model.ChallengeEvaluationResult
import com.jsacademy.app.domain.model.ChallengeSubmission
import com.jsacademy.app.domain.model.Difficulty
import com.jsacademy.app.domain.model.QuestionType
import com.jsacademy.app.domain.model.QuizQuestion
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import com.jsacademy.app.ui.components.DifficultyBadge
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsCodeBlock
import com.jsacademy.app.ui.components.JsCodeEditor
import com.jsacademy.app.ui.components.JsProgressRing
import com.jsacademy.app.ui.theme.JSCodeFontFamily
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import kotlinx.coroutines.launch

@Composable
fun PracticeScreen(
    challenges: List<Challenge>,
    submissions: Map<String, ChallengeSubmission>,
    dailyChallenge: Challenge?,
    dailyCompletedToday: Boolean,
    onOpenChallenge: (String, Boolean) -> Unit,
    onOpenPlayground: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = JSAcademyThemeExtras.semantic
    var selectedDiff by remember { mutableStateOf<Difficulty?>(null) }
    var selectedCat by remember { mutableStateOf<ChallengeCategory?>(null) }

    val filtered = challenges.filter { ch ->
        (selectedDiff == null || ch.difficulty == selectedDiff) &&
            (selectedCat == null || ch.category == selectedCat)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Practice & Challenges", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${submissions.values.count { it.solved }}/${challenges.size} solved offline in QuickJS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onOpenPlayground,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Terminal, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sandbox")
                }
            }
        }

        if (dailyChallenge != null) {
            item {
                JsCard(
                    onClick = { onOpenChallenge(dailyChallenge.id, true) },
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (dailyCompletedToday) "DAILY CHALLENGE • COMPLETED" else "DAILY CHALLENGE • +50 BONUS XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (dailyCompletedToday) semantic.success else MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        DifficultyBadge(dailyChallenge.difficulty)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(dailyChallenge.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        dailyChallenge.problemStatement,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = selectedDiff == null, onClick = { selectedDiff = null }, label = { Text("All") })
                listOf(Difficulty.BEGINNER, Difficulty.INTERMEDIATE, Difficulty.ADVANCED).forEach { diff ->
                    FilterChip(selected = selectedDiff == diff, onClick = { selectedDiff = diff }, label = { Text(diff.label) })
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = selectedCat == null, onClick = { selectedCat = null }, label = { Text("Any Type") })
                ChallengeCategory.entries.forEach { cat ->
                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat.label) })
                }
            }
        }

        items(filtered, key = { it.id }) { ch ->
            val solved = submissions[ch.id]?.solved == true
            JsCard(onClick = { onOpenChallenge(ch.id, ch.id == dailyChallenge?.id) }, padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (solved) semantic.successContainer else MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (solved) Icons.Rounded.CheckCircle else Icons.Rounded.Code,
                            null,
                            tint = if (solved) semantic.success else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            DifficultyBadge(ch.difficulty)
                            Text(ch.category.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(ch.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "+${ch.xpReward} XP • ${ch.testCases.size.coerceAtLeast(1)} check(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    challenge: Challenge,
    submission: ChallengeSubmission?,
    isDaily: Boolean,
    prefs: UserPreferences,
    engine: CodeExecutionEngine,
    onRecordAttempt: (String, Boolean) -> Unit,
    onAskTutor: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val scope = rememberCoroutineScope()
    val isOptionQuiz = challenge.options.isNotEmpty() && challenge.testCases.isEmpty()

    var editorValue by remember(challenge.id) {
        mutableStateOf(TextFieldValue(submission?.lastCode?.ifBlank { challenge.starterCode } ?: challenge.starterCode))
    }
    var selectedOption by remember(challenge.id) { mutableStateOf("") }
    var revealedHints by remember(challenge.id) { mutableIntStateOf(0) }
    var hasAttempted by remember(challenge.id) { mutableStateOf((submission?.attempts ?: 0) > 0 || submission?.solved == true) }
    var showSolution by remember(challenge.id) { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var evalResult by remember(challenge.id) { mutableStateOf<ChallengeEvaluationResult?>(null) }

    fun submitAttempt() {
        val codeOrChoice = if (isOptionQuiz) selectedOption else editorValue.text
        scope.launch {
            isRunning = true
            val res = engine.evaluateChallenge(codeOrChoice, challenge, timeoutMs = prefs.executionTimeoutMs + 500L)
            evalResult = res
            hasAttempted = true
            onRecordAttempt(codeOrChoice, res.allPassed)
            isRunning = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(challenge.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                JsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            DifficultyBadge(challenge.difficulty)
                            Text(challenge.category.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "+${challenge.xpReward + if (isDaily) 50 else 0} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.warning,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(challenge.problemStatement, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(10.dp)
                        ) {
                            Text("Example Input", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(challenge.exampleInput, style = MaterialTheme.typography.bodySmall, fontFamily = JSCodeFontFamily)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(10.dp)
                        ) {
                            Text("Expected Output", style = MaterialTheme.typography.labelSmall, color = semantic.success)
                            Text(challenge.expectedOutput, style = MaterialTheme.typography.bodySmall, fontFamily = JSCodeFontFamily)
                        }
                    }
                }
            }

            if (isOptionQuiz) {
                item {
                    JsCard {
                        Text("Select the exact output:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        challenge.options.forEach { opt ->
                            val isSel = selectedOption == opt
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(
                                        1.5.dp,
                                        if (isSel) MaterialTheme.colorScheme.primary else semantic.cardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedOption = opt }
                                    .padding(14.dp)
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyMedium, fontFamily = JSCodeFontFamily)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = ::submitAttempt,
                            enabled = selectedOption.isNotBlank() && !isRunning,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Answer")
                        }
                    }
                }
            } else {
                item {
                    JsCodeEditor(
                        value = editorValue,
                        onValueChange = { editorValue = it },
                        fontSizeSp = prefs.editorFontSizeSp,
                        tabSpaces = prefs.editorTabSpaces,
                        autoCloseBrackets = prefs.autoCloseBrackets,
                        isRunning = isRunning,
                        onRun = ::submitAttempt,
                        onStop = { engine.stopActiveExecution() },
                        onReset = {
                            editorValue = TextFieldValue(challenge.starterCode)
                            evalResult = null
                        },
                        minHeightDp = 210
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = ::submitAttempt,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRunning) "Running Test Cases..." else "Submit & Run Tests")
                    }
                }
            }

            // Evaluation results
            evalResult?.let { res ->
                item {
                    JsCard(
                        borderColor = if (res.allPassed) semantic.success else semantic.error
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                if (res.allPassed) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                null,
                                tint = if (res.allPassed) semantic.success else semantic.error
                            )
                            Text(
                                if (res.allPassed) "All tests passed! Great job!" else "Some tests failed — inspect below",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (res.allPassed) semantic.success else semantic.error
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        res.results.forEach { tc ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (tc.passed) semantic.successContainer else semantic.errorContainer)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "${if (tc.passed) "✓ PASS" else "✕ FAIL"} • ${tc.description}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tc.passed) semantic.success else semantic.error
                                )
                                if (!tc.passed) {
                                    Text("Expected: ${tc.expected}", style = MaterialTheme.typography.bodySmall, fontFamily = JSCodeFontFamily)
                                    Text("Actual:   ${tc.actual}", style = MaterialTheme.typography.bodySmall, fontFamily = JSCodeFontFamily)
                                }
                            }
                        }
                        if (!res.allPassed && res.fatalError != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Ask Tutor to explain this error →",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.clickable { onAskTutor(res.fatalError, editorValue.text) }
                            )
                        }
                    }
                }
            }

            // Hints & Unlockable Solution (only after an attempt!)
            item {
                JsCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (revealedHints < challenge.hints.size) {
                            OutlinedButton(
                                onClick = { revealedHints++ },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hint (${revealedHints}/${challenge.hints.size})")
                            }
                        }
                        OutlinedButton(
                            onClick = { showSolution = !showSolution },
                            enabled = hasAttempted,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                when {
                                    !hasAttempted -> "Attempt First to Unlock Solution"
                                    showSolution -> "Hide Solution"
                                    else -> "Show Solution"
                                }
                            )
                        }
                    }
                    if (revealedHints > 0) {
                        Spacer(Modifier.height(10.dp))
                        challenge.hints.take(revealedHints).forEachIndexed { i, hint ->
                            Text("Hint ${i + 1}: $hint", style = MaterialTheme.typography.bodySmall, color = semantic.warning, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                    if (showSolution && hasAttempted) {
                        Spacer(Modifier.height(10.dp))
                        JsCodeBlock(code = challenge.solutionCode, title = "Reference Solution")
                        Spacer(Modifier.height(6.dp))
                        Text(challenge.solutionExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    moduleTitle: String,
    questions: List<QuizQuestion>,
    onFinishQuiz: (score: Int, total: Int, incorrectIds: List<String>) -> Unit,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    val arrangedOrder = remember { mutableStateListOf<Int>() }
    val answers = remember { mutableStateMapOf<String, String>() }
    var checkedCurrent by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var reviewingIncorrect by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Quiz") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } }) }
        ) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) {
                Text("No quiz questions found for this module.")
            }
        }
        return
    }

    val score = questions.count { q -> answers[q.id] == q.correctAnswer }
    val incorrectQuestions = questions.filter { q -> answers[q.id] != q.correctAnswer }
    val passed = (score.toFloat() / questions.size.toFloat()) >= 0.7f

    fun resetQuiz() {
        currentIndex = 0
        selectedOption = null
        arrangedOrder.clear()
        answers.clear()
        checkedCurrent = false
        finished = false
        reviewingIncorrect = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(moduleTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (finished && !reviewingIncorrect) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                JsProgressRing(
                    progress = score.toFloat() / questions.size.toFloat(),
                    size = 128.dp,
                    strokeWidth = 12.dp,
                    activeColor = if (passed) semantic.success else semantic.warning,
                    centerLabel = "$score/${questions.size}"
                )
                Spacer(Modifier.height(20.dp))
                Icon(
                    Icons.Rounded.EmojiEvents,
                    null,
                    tint = if (passed) semantic.success else semantic.warning,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (passed) "Module Test Passed!" else "Keep Practicing!",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (passed) {
                        val bonus = if (score == questions.size) 125 else 100
                        "You scored ${(score * 100 / questions.size)}%! Earned up to +$bonus XP (first pass)."
                    } else {
                        "Score at least 70% to mark this module complete."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))
                if (incorrectQuestions.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { reviewingIncorrect = true },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Review Incorrect Answers (${incorrectQuestions.size})")
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Button(
                    onClick = ::resetQuiz,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry Quiz")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back to Module")
                }
            }
        } else if (reviewingIncorrect) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Review Incorrect Answers", style = MaterialTheme.typography.headlineSmall)
                }
                items(incorrectQuestions) { q ->
                    JsCard(borderColor = semantic.error.copy(alpha = 0.5f)) {
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall)
                        if (q.codeSnippet.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            JsCodeBlock(code = q.codeSnippet, showLineNumbers = false)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Your answer: ${answers[q.id] ?: "—"}", style = MaterialTheme.typography.bodySmall, color = semantic.error)
                        Text("Correct: ${q.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = semantic.success)
                        Spacer(Modifier.height(4.dp))
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item {
                    Button(onClick = { reviewingIncorrect = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to Summary")
                    }
                }
            }
        } else {
            val q = questions[currentIndex]
            val userChoice = if (q.type == QuestionType.ARRANGE_CODE) {
                arrangedOrder.joinToString(",")
            } else selectedOption
            val isCorrect = userChoice == q.correctAnswer

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Question ${currentIndex + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium)
                            Text(q.type.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                item {
                    JsCard {
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                        if (q.codeSnippet.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            JsCodeBlock(code = q.codeSnippet, showLineNumbers = false)
                        }
                    }
                }

                if (q.type == QuestionType.ARRANGE_CODE && q.arrangeLines.isNotEmpty()) {
                    item {
                        JsCard {
                            Text("Tap lines in the correct execution order:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(8.dp))
                            q.arrangeLines.forEachIndexed { idx, line ->
                                val pos = arrangedOrder.indexOf(idx)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .border(
                                            1.5.dp,
                                            if (pos >= 0) MaterialTheme.colorScheme.primary else semantic.cardBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable(enabled = !checkedCurrent) {
                                            if (pos >= 0) arrangedOrder.remove(idx) else arrangedOrder.add(idx)
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (pos >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            if (pos >= 0) "${pos + 1}" else "•",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (pos >= 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(line, style = MaterialTheme.typography.bodySmall, fontFamily = JSCodeFontFamily)
                                }
                            }
                        }
                    }
                } else {
                    items(q.options) { opt ->
                        val selected = selectedOption == opt
                        val borderColor = when {
                            checkedCurrent && opt == q.correctAnswer -> semantic.success
                            checkedCurrent && selected -> semantic.error
                            selected -> MaterialTheme.colorScheme.primary
                            else -> semantic.cardBorder
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(enabled = !checkedCurrent) { selectedOption = opt }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                if (checkedCurrent) {
                    item {
                        JsCard(
                            containerColor = if (isCorrect) semantic.successContainer else semantic.errorContainer,
                            borderColor = if (isCorrect) semantic.success else semantic.error
                        ) {
                            Text(
                                if (isCorrect) "Correct!" else "Incorrect — Answer: ${q.correctAnswer}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) semantic.success else semantic.error
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    if (!checkedCurrent) {
                        val ready = if (q.type == QuestionType.ARRANGE_CODE) arrangedOrder.size == q.arrangeLines.size else selectedOption != null
                        Button(
                            onClick = {
                                answers[q.id] = userChoice.orEmpty()
                                checkedCurrent = true
                            },
                            enabled = ready,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Check Answer")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex++
                                    selectedOption = null
                                    arrangedOrder.clear()
                                    checkedCurrent = false
                                } else {
                                    finished = true
                                    val finalScore = questions.count { answers[it.id] == it.correctAnswer }
                                    val missed = questions.filter { answers[it.id] != it.correctAnswer }.map { it.id }
                                    onFinishQuiz(finalScore, questions.size, missed)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (currentIndex + 1 < questions.size) "Next Question" else "See Results")
                        }
                    }
                }
            }
        }
    }
}
