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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jsacademy.app.domain.model.AssistantMessage
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.ReferenceCategory
import com.jsacademy.app.domain.model.ReferenceEntry
import com.jsacademy.app.domain.model.ThemeMode
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.AssistantService
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsCodeBlock
import com.jsacademy.app.ui.components.RuntimeBadge
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    modules: List<CurriculumModule>,
    lessons: List<Lesson>,
    challenges: List<Challenge>,
    references: List<ReferenceEntry>,
    bookmarkedIds: Set<String>,
    onOpenModule: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenChallenge: (String) -> Unit,
    onOpenInPlayground: (String) -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedRefCat by remember { mutableStateOf<ReferenceCategory?>(null) }
    val q = query.trim().lowercase()

    val matchedRefs = references.filter { r ->
        (selectedRefCat == null || r.category == selectedRefCat) &&
            (q.isEmpty() || r.title.lowercase().contains(q) || r.summary.lowercase().contains(q) || r.syntax.lowercase().contains(q))
    }
    val matchedLessons = if (q.length >= 2) lessons.filter {
        it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
    } else emptyList()
    val matchedModules = if (q.length >= 2) modules.filter {
        it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
    } else emptyList()
    val matchedChallenges = if (q.length >= 2) challenges.filter {
        it.title.lowercase().contains(q) || it.problemStatement.lowercase().contains(q)
    } else emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search & Reference") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(p),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search keywords, methods, lessons, errors...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = selectedRefCat == null, onClick = { selectedRefCat = null }, label = { Text("All Refs") })
                    ReferenceCategory.entries.forEach { cat ->
                        FilterChip(selected = selectedRefCat == cat, onClick = { selectedRefCat = cat }, label = { Text(cat.label) })
                    }
                }
            }

            if (matchedModules.isNotEmpty()) {
                item { Text("Modules (${matchedModules.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary) }
                items(matchedModules, key = { "mod_${it.id}" }) { mod ->
                    JsCard(onClick = { onOpenModule(mod.id) }, padding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Module ${mod.number}: ${mod.title}", style = MaterialTheme.typography.titleSmall)
                                Text(mod.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ChevronRight, null)
                        }
                    }
                }
            }

            if (matchedLessons.isNotEmpty()) {
                item { Text("Lessons (${matchedLessons.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary) }
                items(matchedLessons, key = { "les_${it.id}" }) { les ->
                    JsCard(onClick = { onOpenLesson(les.id) }, padding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(les.title, style = MaterialTheme.typography.titleSmall)
                                Text(les.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ChevronRight, null)
                        }
                    }
                }
            }

            if (matchedChallenges.isNotEmpty()) {
                item { Text("Challenges (${matchedChallenges.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary) }
                items(matchedChallenges, key = { "ch_${it.id}" }) { ch ->
                    JsCard(onClick = { onOpenChallenge(ch.id) }, padding = 12.dp) {
                        Text(ch.title, style = MaterialTheme.typography.titleSmall)
                        Text(ch.category.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { Text("JavaScript Reference Library (${matchedRefs.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary) }
            items(matchedRefs, key = { it.id }) { ref ->
                val bookmarked = ref.id in bookmarkedIds
                JsCard(padding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(ref.title, style = MaterialTheme.typography.titleMedium)
                                RuntimeBadge(ref.runtimeEnv)
                            }
                            Text(ref.category.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(
                            onClick = { onToggleBookmark(ref.id, "reference", ref.title, ref.summary) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                "Bookmark",
                                tint = if (bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(ref.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    JsCodeBlock(
                        code = ref.example,
                        title = ref.syntax,
                        runtimeEnv = ref.runtimeEnv,
                        showLineNumbers = false,
                        fontSizeSp = 12,
                        onTryInPlayground = { onOpenInPlayground(it) }
                    )
                    if (ref.output.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Output: ${ref.output}", style = MaterialTheme.typography.labelSmall, color = JSAcademyThemeExtras.semantic.success)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    initialError: String,
    initialCode: String,
    prefs: UserPreferences,
    assistantService: AssistantService,
    onOpenLesson: (String) -> Unit,
    onOpenInPlayground: (String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val messages = remember {
        mutableStateListOf(
            AssistantMessage(
                id = "welcome",
                isUser = false,
                text = "Hi ${prefs.learnerName}! I'm your JS Academy Learning Assistant. I work 100% offline with zero API keys inside the app.\n\nAsk me to explain any concept, debug an error message, break down code line by line, quiz you, or suggest your next lesson!",
                sourceLabel = "Local Tutor • Ready"
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }

    fun send(prompt: String, code: String = "", error: String = "") {
        val clean = prompt.trim()
        if (clean.isEmpty() && error.isEmpty()) return
        messages.add(
            AssistantMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = clean.ifEmpty { "Explain this error: $error" },
                codeSnippet = code
            )
        )
        inputText = ""
        scope.launch {
            isThinking = true
            val reply = assistantService.respond(
                userPrompt = clean.ifEmpty { "Explain error: $error" },
                codeContext = code,
                errorContext = error,
                endpointUrl = prefs.assistantEndpointUrl
            )
            messages.add(reply)
            isThinking = false
        }
    }

    LaunchedEffect(initialError) {
        if (initialError.isNotBlank()) {
            send("Explain this JavaScript error and how to fix it.", initialCode, initialError)
        }
    }

    val quickChips = listOf(
        "Explain closures",
        "Event loop order",
        "map vs filter vs reduce",
        "What should I learn next?",
        "Quiz me on arrays"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        Text("JS Learning Assistant")
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        Column(modifier = Modifier.fillMaxSize().padding(p)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickChips.forEach { chip ->
                    FilterChip(selected = false, onClick = { send(chip) }, label = { Text(chip) })
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (msg.isUser) 0.85f else 0.96f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (msg.isUser) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!msg.isUser) {
                                    Text(msg.sourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                if (msg.codeSnippet.isNotBlank()) {
                                    JsCodeBlock(
                                        code = msg.codeSnippet,
                                        showLineNumbers = false,
                                        fontSizeSp = 12,
                                        onTryInPlayground = { onOpenInPlayground(it) }
                                    )
                                }
                                if (msg.suggestedLessonId != null) {
                                    OutlinedButton(
                                        onClick = { onOpenLesson(msg.suggestedLessonId) },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Open Recommended Lesson →")
                                    }
                                }
                            }
                        }
                    }
                }
                if (isThinking) {
                    item {
                        Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask a JS question or paste code...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(
                    onClick = { send(inputText) },
                    enabled = inputText.isNotBlank() && !isThinking,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onUpdateName: (String) -> Unit,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateBeginnerMode: (Boolean) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onUpdateFontSize: (Int) -> Unit,
    onUpdateTabSpaces: (Int) -> Unit,
    onUpdateAutoClose: (Boolean) -> Unit,
    onUpdateTimeout: (Long) -> Unit,
    onUpdateAssistantEndpoint: (String) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var nameInput by remember(prefs.learnerName) { mutableStateOf(prefs.learnerName) }
    var endpointInput by remember(prefs.assistantEndpointUrl) { mutableStateOf(prefs.assistantEndpointUrl) }
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?") },
            text = { Text("This clears completed lessons, quiz attempts, challenges, projects, XP, streaks, achievements, and certificates. Your saved snippets and bookmarks stay intact.") },
            confirmButton = {
                TextButton(onClick = {
                    onResetProgress()
                    showResetDialog = false
                }) { Text("Reset", color = JSAcademyThemeExtras.semantic.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(p),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                JsCard {
                    Text("Profile", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your name (used on certificates)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onUpdateName(nameInput) }, shape = RoundedCornerShape(10.dp)) {
                        Text("Save Name")
                    }
                }
            }

            item {
                JsCard {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onUpdateTheme(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Beginner Explanation Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Default lessons to simple English", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = prefs.beginnerMode, onCheckedChange = onUpdateBeginnerMode)
                    }
                }
            }

            item {
                JsCard {
                    Text("Daily Learning Goal: ${prefs.dailyGoalXp} XP", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = prefs.dailyGoalXp.toFloat(),
                        onValueChange = { onUpdateDailyGoal(((it / 50f).toInt() * 50).coerceIn(50, 500)) },
                        valueRange = 50f..500f,
                        steps = 8
                    )
                }
            }

            item {
                JsCard {
                    Text("Code Editor & Sandbox", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Font size: ${prefs.editorFontSizeSp} sp", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = prefs.editorFontSizeSp.toFloat(),
                        onValueChange = { onUpdateFontSize(it.toInt()) },
                        valueRange = 11f..20f
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Indent:", style = MaterialTheme.typography.bodySmall)
                        listOf(2, 4).forEach { sp ->
                            FilterChip(
                                selected = prefs.editorTabSpaces == sp,
                                onClick = { onUpdateTabSpaces(sp) },
                                label = { Text("$sp spaces") }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-close brackets & quotes", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = prefs.autoCloseBrackets, onCheckedChange = onUpdateAutoClose)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("QuickJS Timeout: ${prefs.executionTimeoutMs} ms", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = prefs.executionTimeoutMs.toFloat(),
                        onValueChange = { onUpdateTimeout(((it / 500f).toLong() * 500L).coerceIn(500L, 5000L)) },
                        valueRange = 500f..5000f,
                        steps = 8
                    )
                }
            }

            item {
                JsCard {
                    Text("Optional AI Backend Proxy (Advanced)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "JS Academy never stores API keys inside the app. Leave blank to use the built-in offline tutor, or provide your own HTTPS proxy URL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = endpointInput,
                        onValueChange = { endpointInput = it },
                        placeholder = { Text("https://your-backend.example/assistant") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { onUpdateAssistantEndpoint(endpointInput) }, shape = RoundedCornerShape(10.dp)) {
                        Text("Save Endpoint")
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = JSAcademyThemeExtras.semantic.error)
                ) {
                    Text("Reset Learning Progress")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "JS Academy v1.0.0 • Offline QuickJS Runtime • Learn. Code. Build. Master JavaScript.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onComplete: (name: String, dailyGoalXp: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var goalXp by remember { mutableStateOf(150) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.RocketLaunch, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("JS Academy", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(
            "Learn. Code. Build. Master JavaScript.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "22 structured modules, 52 interactive lessons, 30 coding challenges, 15 real projects, and a built-in offline QuickJS code editor.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("What should we call you?") },
            placeholder = { Text("Developer") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))
        Text("Pick your daily learning goal", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(100 to "Casual", 150 to "Steady", 250 to "Intense").forEach { (xp, label) ->
                FilterChip(
                    selected = goalXp == xp,
                    onClick = { goalXp = xp },
                    label = { Text("$label ($xp XP)") }
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = { onComplete(name.ifBlank { "Developer" }, goalXp) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Start Learning JavaScript", style = MaterialTheme.typography.titleMedium)
        }
    }
}
