package com.jsacademy.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.jsacademy.app.domain.model.Difficulty
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.ProjectProgress
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import com.jsacademy.app.ui.components.DifficultyBadge
import com.jsacademy.app.ui.components.HtmlPreviewDialog
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsCodeEditor
import com.jsacademy.app.ui.components.OutputConsole
import com.jsacademy.app.ui.components.RuntimeBadge
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import kotlinx.coroutines.launch

@Composable
fun ProjectsScreen(
    projects: List<Project>,
    progressMap: Map<String, ProjectProgress>,
    onOpenProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = JSAcademyThemeExtras.semantic
    var selectedDiff by remember { mutableStateOf<Difficulty?>(null) }
    val filtered = projects.filter { selectedDiff == null || it.difficulty == selectedDiff }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Project Lab", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${progressMap.values.count { it.completed }}/${projects.size} completed • Build real JavaScript apps",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = selectedDiff == null, onClick = { selectedDiff = null }, label = { Text("All (${projects.size})") })
                listOf(Difficulty.BEGINNER, Difficulty.INTERMEDIATE, Difficulty.ADVANCED).forEach { diff ->
                    FilterChip(
                        selected = selectedDiff == diff,
                        onClick = { selectedDiff = diff },
                        label = { Text(diff.label) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { proj ->
            val prog = progressMap[proj.id]
            val doneTasks = prog?.completedTaskIds?.size ?: 0
            val totalTasks = proj.tasks.size.coerceAtLeast(1)
            val completed = prog?.completed == true

            JsCard(onClick = { onOpenProject(proj.id) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (completed) semantic.successContainer else MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.FolderSpecial,
                            null,
                            tint = if (completed) semantic.success else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            DifficultyBadge(proj.difficulty)
                            RuntimeBadge(proj.runtimeEnv)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(proj.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            proj.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { doneTasks.toFloat() / totalTasks.toFloat() },
                                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                color = if (completed) semantic.success else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                "$doneTasks/$totalTasks • +${proj.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
fun ProjectDetailScreen(
    project: Project,
    progress: ProjectProgress?,
    isBookmarked: Boolean,
    prefs: UserPreferences,
    engine: CodeExecutionEngine,
    onToggleTask: (String) -> Unit,
    onSaveCode: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onAskTutor: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val scope = rememberCoroutineScope()
    var editorValue by remember(project.id) {
        mutableStateOf(TextFieldValue(progress?.savedCode?.ifBlank { project.starterCode } ?: project.starterCode))
    }
    var execResult by remember(project.id) { mutableStateOf<ExecutionResult?>(null) }
    var isRunning by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }

    if (showPreview && project.htmlPreviewCode.isNotBlank()) {
        HtmlPreviewDialog(
            title = project.title,
            htmlContent = project.htmlPreviewCode,
            onDismiss = { showPreview = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            "Bookmark",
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
            item {
                JsCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        DifficultyBadge(project.difficulty)
                        RuntimeBadge(project.runtimeEnv)
                        Text("+${project.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = semantic.warning, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(project.overview, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(10.dp))
                    Text("Skills: ${project.skillsRequired.joinToString(" • ")}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    if (project.htmlPreviewCode.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { showPreview = true },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Preview, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Launch Interactive Live Preview")
                        }
                    }
                }
            }

            item {
                JsCard {
                    Text("Step-by-Step Guide", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    project.instructions.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Expected Result: ${project.expectedResult}", style = MaterialTheme.typography.bodySmall, color = semantic.success)
                }
            }

            item {
                Text("Starter Code & Interactive Lab", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                JsCodeEditor(
                    value = editorValue,
                    onValueChange = {
                        editorValue = it
                        onSaveCode(it.text)
                    },
                    fontSizeSp = prefs.editorFontSizeSp,
                    tabSpaces = prefs.editorTabSpaces,
                    autoCloseBrackets = prefs.autoCloseBrackets,
                    isRunning = isRunning,
                    onRun = {
                        scope.launch {
                            isRunning = true
                            execResult = engine.execute(editorValue.text, timeoutMs = prefs.executionTimeoutMs)
                            isRunning = false
                        }
                    },
                    onStop = { engine.stopActiveExecution() },
                    onReset = {
                        editorValue = TextFieldValue(project.starterCode)
                        onSaveCode(project.starterCode)
                        execResult = null
                    },
                    minHeightDp = 210
                )
                Spacer(Modifier.height(8.dp))
                OutputConsole(
                    result = execResult,
                    isRunning = isRunning,
                    onClear = { execResult = null },
                    onExplainError = { err -> onAskTutor(err, editorValue.text) }
                )
            }

            item {
                JsCard {
                    Text("Completion Checklist", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Check off every task to complete this project and earn +${project.xpReward} XP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    val doneSet = progress?.completedTaskIds.orEmpty()
                    project.tasks.forEach { t ->
                        val checked = t.id in doneSet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleTask(t.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onToggleTask(t.id) })
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(t.title, style = MaterialTheme.typography.titleSmall)
                                Text(t.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(t.stepByStep, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
