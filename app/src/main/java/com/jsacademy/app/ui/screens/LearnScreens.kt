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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.jsacademy.app.domain.model.CurriculumLevel
import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.LessonProgress
import com.jsacademy.app.domain.model.QuizAttempt
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsCodeBlock
import com.jsacademy.app.ui.components.JsCodeEditor
import com.jsacademy.app.ui.components.OutputConsole
import com.jsacademy.app.ui.components.RuntimeBadge
import com.jsacademy.app.ui.components.iconForKey
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
    levels: List<CurriculumLevel>,
    modules: List<CurriculumModule>,
    lessonProgress: Map<String, LessonProgress>,
    quizAttempts: List<QuizAttempt>,
    onOpenModule: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    val passedModuleIds = remember(quizAttempts) { quizAttempts.filter { it.passed }.map { it.moduleId }.toSet() }
    val filteredLevels = levels.filter { selectedLevel == null || it.number == selectedLevel }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Curriculum", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${modules.size} modules • ${modules.sumOf { it.lessons.size }} interactive lessons",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Icon(Icons.Rounded.Search, "Search curriculum")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    label = { Text("All Levels") }
                )
                levels.forEach { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl.number,
                        onClick = { selectedLevel = lvl.number },
                        label = { Text("Level ${lvl.number}") }
                    )
                }
            }
        }

        filteredLevels.forEach { level ->
            val lvlModules = modules.filter { it.level == level.number }
            item(key = "lvl_${level.number}") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = "LEVEL ${level.number} • ${level.subtitle.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(level.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        level.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(lvlModules, key = { it.id }) { mod ->
                val doneCount = mod.lessons.count { lessonProgress[it.id]?.completed == true }
                val total = mod.lessons.size.coerceAtLeast(1)
                val fraction = doneCount.toFloat() / total.toFloat()
                val quizPassed = mod.id in passedModuleIds
                val semantic = JSAcademyThemeExtras.semantic

                JsCard(onClick = { onOpenModule(mod.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (quizPassed && doneCount == total) semantic.successContainer
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForKey(mod.iconKey),
                                null,
                                tint = if (quizPassed && doneCount == total) semantic.success else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Module ${mod.number}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                RuntimeBadge(mod.runtimeEnv)
                            }
                            Text(mod.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                mod.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                    color = if (doneCount == total) semantic.success else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    "$doneCount/$total" + if (quizPassed) " • Quiz ✓" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (quizPassed) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    module: CurriculumModule,
    lessonProgress: Map<String, LessonProgress>,
    quizAttempts: List<QuizAttempt>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onStartQuiz: (String) -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val bestAttempt = quizAttempts.filter { it.moduleId == module.id }.maxByOrNull { it.score }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Module ${module.number}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        RuntimeBadge(module.runtimeEnv)
                        Text("Level ${module.level} • ~${module.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(module.title, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(module.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (module.topicsCovered.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Topics Covered", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            module.topicsCovered.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Text("Lessons (${module.lessons.size})", style = MaterialTheme.typography.titleMedium)
            }

            items(module.lessons.sortedBy { it.orderIndex }, key = { it.id }) { lesson ->
                val done = lessonProgress[lesson.id]?.completed == true
                JsCard(onClick = { onOpenLesson(lesson.id) }, padding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (done) semantic.successContainer else MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = semantic.success, modifier = Modifier.size(20.dp))
                            } else {
                                Text("${lesson.orderIndex}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${lesson.estimatedMinutes} min • +${lesson.xpReward} XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                JsCard(
                    onClick = { onStartQuiz(module.id) },
                    borderColor = if (bestAttempt?.passed == true) semantic.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Quiz,
                            null,
                            tint = if (bestAttempt?.passed == true) semantic.success else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Module Completion Test", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (bestAttempt != null) {
                                    "Best score: ${bestAttempt.score}/${bestAttempt.totalQuestions}" + if (bestAttempt.passed) " (Passed)" else " (70% needed)"
                                } else {
                                    "${module.moduleQuiz.size} questions • Pass with 70%+ for +100 XP"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (bestAttempt?.passed == true) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onStartQuiz(module.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text(if (bestAttempt != null) "Retry" else "Start")
                        }
                    }
                }
            }

            if (module.keyTakeaways.isNotEmpty()) {
                item {
                    JsCard {
                        Text("Key Takeaways", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(6.dp))
                        module.keyTakeaways.forEach { point ->
                            Text("• $point", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonViewerScreen(
    lesson: Lesson,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    nextLessonId: String?,
    prefs: UserPreferences,
    engine: CodeExecutionEngine,
    onToggleBeginnerMode: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenInPlayground: (String) -> Unit,
    onAskTutor: (String, String) -> Unit,
    onCompleteLesson: (Boolean) -> Unit,
    onGoNextLesson: (String) -> Unit,
    onGoModuleQuiz: (String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val scope = rememberCoroutineScope()
    var beginnerMode by remember(prefs.beginnerMode) { mutableStateOf(prefs.beginnerMode) }
    var editorValue by remember(lesson.id) { mutableStateOf(TextFieldValue(lesson.practiceTask.starterCode)) }
    var showHint by remember(lesson.id) { mutableStateOf(false) }
    var showSolution by remember(lesson.id) { mutableStateOf(false) }
    var execResult by remember(lesson.id) { mutableStateOf<ExecutionResult?>(null) }
    var isRunning by remember { mutableStateOf(false) }
    var selectedMiniOption by remember(lesson.id) { mutableStateOf<String?>(null) }
    var miniQuizChecked by remember(lesson.id) { mutableStateOf(false) }
    var justEarnedXp by remember(lesson.id) { mutableStateOf(false) }

    val miniCorrect = selectedMiniOption != null && selectedMiniOption == lesson.miniQuiz?.correctAnswer

    fun runTaskCode() {
        scope.launch {
            isRunning = true
            execResult = engine.execute(editorValue.text, timeoutMs = prefs.executionTimeoutMs)
            isRunning = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
            // Header + Beginner mode toggle
            item {
                JsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RuntimeBadge(lesson.runtimeEnv)
                        Text("${lesson.estimatedMinutes} min • +${lesson.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(lesson.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Beginner Explanation Mode", style = MaterialTheme.typography.labelMedium)
                            Text(
                                if (beginnerMode) "Simple English active" else "Detailed Deep Dive active",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = beginnerMode,
                            onCheckedChange = {
                                beginnerMode = it
                                onToggleBeginnerMode(it)
                            }
                        )
                    }
                }
            }

            // Explanation
            item {
                JsCard {
                    Text(
                        if (beginnerMode) "1. Simple Explanation" else "1. Detailed Explanation",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (beginnerMode) lesson.simpleExplanation else lesson.detailedExplanation,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (beginnerMode) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Switch off Beginner Mode above anytime to read the deep technical dive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Terminology glossary
            if (lesson.terminology.isNotEmpty()) {
                item {
                    JsCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.MenuBook, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Text("Key Terms", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        lesson.terminology.forEach { (term, def) ->
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text(term, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Text(def, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Syntax Block
            item {
                Text("2. Syntax", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                JsCodeBlock(
                    code = lesson.syntax,
                    title = "Syntax Pattern",
                    showLineNumbers = false,
                    fontSizeSp = prefs.editorFontSizeSp - 1
                )
            }

            // Real Code Example + Line-by-line + Expected Output
            item {
                Text("3. Code Example", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                JsCodeBlock(
                    code = lesson.codeExample.code,
                    title = lesson.codeExample.title,
                    runtimeEnv = lesson.codeExample.runtimeEnv,
                    fontSizeSp = prefs.editorFontSizeSp - 1,
                    onTryInPlayground = { onOpenInPlayground(it) }
                )
                Spacer(Modifier.height(8.dp))
                JsCard(padding = 12.dp) {
                    Text("Expected Output", style = MaterialTheme.typography.labelMedium, color = semantic.success)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lesson.codeExample.expectedOutput,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = com.jsacademy.app.ui.theme.JSCodeFontFamily
                    )
                }
            }

            if (lesson.codeExample.lineExplanations.isNotEmpty()) {
                item {
                    JsCard {
                        Text("4. Line-by-Line Breakdown", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp))
                        lesson.codeExample.lineExplanations.forEachIndexed { idx, le ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    "${idx + 1}. ${le.line}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = com.jsacademy.app.ui.theme.JSCodeFontFamily,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    le.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Practical Apps, Common Mistakes, Notes
            item {
                JsCard {
                    if (lesson.practicalApplications.isNotEmpty()) {
                        Text("Practical Applications", style = MaterialTheme.typography.titleSmall, color = semantic.success)
                        Spacer(Modifier.height(4.dp))
                        lesson.practicalApplications.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (lesson.commonMistakes.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.WarningAmber, null, tint = semantic.warning, modifier = Modifier.size(16.dp))
                            Text("Common Mistakes", style = MaterialTheme.typography.titleSmall, color = semantic.warning)
                        }
                        Spacer(Modifier.height(4.dp))
                        lesson.commonMistakes.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (lesson.importantNotes.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Text("Important Notes", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(Modifier.height(4.dp))
                        lesson.importantNotes.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }

            // Interactive Practice Task
            item {
                Text("5. Interactive Practice Task", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                JsCard {
                    Text(lesson.practiceTask.prompt, style = MaterialTheme.typography.bodyMedium)
                    if (lesson.practiceTask.expectedOutput.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Expected: ${lesson.practiceTask.expectedOutput.replace("\n", " | ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    JsCodeEditor(
                        value = editorValue,
                        onValueChange = { editorValue = it },
                        fontSizeSp = prefs.editorFontSizeSp,
                        tabSpaces = prefs.editorTabSpaces,
                        autoCloseBrackets = prefs.autoCloseBrackets,
                        isRunning = isRunning,
                        onRun = ::runTaskCode,
                        onStop = { engine.stopActiveExecution() },
                        onReset = {
                            editorValue = TextFieldValue(lesson.practiceTask.starterCode)
                            execResult = null
                        },
                        minHeightDp = 150
                    )
                    Spacer(Modifier.height(8.dp))
                    OutputConsole(
                        result = execResult,
                        isRunning = isRunning,
                        onClear = { execResult = null },
                        onExplainError = { err -> onAskTutor(err, editorValue.text) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showHint = !showHint }, shape = RoundedCornerShape(10.dp)) {
                            Text(if (showHint) "Hide Hint" else "Hint")
                        }
                        if (lesson.practiceTask.solutionCode.isNotBlank()) {
                            OutlinedButton(onClick = { showSolution = !showSolution }, shape = RoundedCornerShape(10.dp)) {
                                Text(if (showSolution) "Hide Solution" else "Solution")
                            }
                        }
                    }
                    if (showHint) {
                        Spacer(Modifier.height(8.dp))
                        Text("Hint: ${lesson.practiceTask.hint}", style = MaterialTheme.typography.bodySmall, color = semantic.warning)
                    }
                    if (showSolution && lesson.practiceTask.solutionCode.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        JsCodeBlock(
                            code = lesson.practiceTask.solutionCode,
                            title = "Sample Solution",
                            onTryInPlayground = { editorValue = TextFieldValue(it) }
                        )
                    }
                }
            }

            // Inline Mini-Quiz
            lesson.miniQuiz?.let { quiz ->
                item {
                    Text("6. Quick Check Quiz (+20 XP bonus)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    JsCard {
                        Text(quiz.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        if (quiz.codeSnippet.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            JsCodeBlock(code = quiz.codeSnippet, showLineNumbers = false)
                        }
                        Spacer(Modifier.height(10.dp))
                        quiz.options.forEach { opt ->
                            val selected = selectedMiniOption == opt
                            val borderColor = when {
                                miniQuizChecked && opt == quiz.correctAnswer -> semantic.success
                                miniQuizChecked && selected -> semantic.error
                                selected -> MaterialTheme.colorScheme.primary
                                else -> semantic.cardBorder
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!miniQuizChecked) selectedMiniOption = opt
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (!miniQuizChecked) {
                            Button(
                                onClick = { miniQuizChecked = true },
                                enabled = selectedMiniOption != null,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Check Answer")
                            }
                        } else {
                            Text(
                                text = (if (miniCorrect) "Correct! " else "Not quite. ") + quiz.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (miniCorrect) semantic.success else semantic.warning
                            )
                        }
                    }
                }
            }

            // Completion Button
            item {
                if (isCompleted || justEarnedXp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(semantic.successContainer)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = semantic.success)
                        Text(
                            if (justEarnedXp) "Lesson completed! XP awarded." else "You've completed this lesson.",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.success
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isCompleted && !justEarnedXp) {
                        Button(
                            onClick = {
                                onCompleteLesson(miniCorrect)
                                justEarnedXp = true
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Complete (+${lesson.xpReward} XP)")
                        }
                    } else if (nextLessonId != null) {
                        Button(
                            onClick = { onGoNextLesson(nextLessonId) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Next Lesson")
                        }
                    } else {
                        Button(
                            onClick = { onGoModuleQuiz(lesson.moduleId) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Quiz, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Take Module Quiz")
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}
