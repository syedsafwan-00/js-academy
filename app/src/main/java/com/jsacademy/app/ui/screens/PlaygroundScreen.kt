package com.jsacademy.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.PlaygroundSnippet
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsCodeEditor
import com.jsacademy.app.ui.components.OutputConsole
import kotlinx.coroutines.launch

private val BUILTIN_EXAMPLES = listOf(
    "Hello ES6+" to """
        const learner = { name: "Developer", stack: ["JS", "QuickJS", "Android"] };
        const { name, stack } = learner;
        console.log(`Welcome, ${'$'}{name}!`);
        console.log("Running on:", stack.join(" + "));
    """.trimIndent(),
    "Array Pipeline" to """
        const orders = [
          { item: "Book", price: 15, paid: true },
          { item: "Pen", price: 4, paid: false },
          { item: "Course", price: 49, paid: true }
        ];
        const totalPaid = orders
          .filter(o => o.paid)
          .reduce((sum, o) => sum + o.price, 0);
        console.log("Paid total:", totalPaid);
    """.trimIndent(),
    "Async / Event Loop" to """
        console.log("1: Synchronous");
        setTimeout(() => console.log("3: setTimeout macrotask"), 20);
        Promise.resolve().then(() => console.log("2: Promise microtask"));
        (async () => {
          const val = await Promise.resolve(42);
          console.log("Async value:", val);
        })();
    """.trimIndent(),
    "Classes & Proxy" to """
        class BankAccount {
          #balance = 0;
          deposit(n) { this.#balance += n; }
          get balance() { return this.#balance; }
        }
        const acct = new BankAccount();
        acct.deposit(150);
        console.log("Balance:", acct.balance);

        const state = new Proxy({ count: 0 }, {
          set(t, k, v, r) {
            console.log(`state.${'$'}{String(k)} = ${'$'}{v}`);
            return Reflect.set(t, k, v, r);
          }
        });
        state.count = 1;
        state.count = 2;
    """.trimIndent(),
    "Infinite Loop Test" to """
        // Watch QuickJS safely stop an infinite loop!
        let n = 0;
        while (true) {
          n++;
        }
    """.trimIndent()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
    initialCode: String,
    snippets: List<PlaygroundSnippet>,
    prefs: UserPreferences,
    engine: CodeExecutionEngine,
    onSaveSnippet: (String, String) -> Unit,
    onDeleteSnippet: (Long) -> Unit,
    onAskTutor: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val defaultCode = initialCode.ifBlank { BUILTIN_EXAMPLES.first().second }
    var editorValue by remember(initialCode) { mutableStateOf(TextFieldValue(defaultCode)) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<ExecutionResult?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showSnippetsDialog by remember { mutableStateOf(false) }
    var snippetTitle by remember { mutableStateOf("") }

    fun runCode() {
        scope.launch {
            isRunning = true
            result = engine.execute(editorValue.text, timeoutMs = prefs.executionTimeoutMs)
            isRunning = false
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Snippet Offline") },
            text = {
                OutlinedTextField(
                    value = snippetTitle,
                    onValueChange = { snippetTitle = it },
                    label = { Text("Snippet title") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveSnippet(snippetTitle, editorValue.text)
                    snippetTitle = ""
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSnippetsDialog) {
        AlertDialog(
            onDismissRequest = { showSnippetsDialog = false },
            title = { Text("Saved Snippets (${snippets.size})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (snippets.isEmpty()) {
                        Text("No saved snippets yet. Tap the save icon to store code locally.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        snippets.forEach { sn ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    editorValue = TextFieldValue(sn.code)
                                    showSnippetsDialog = false
                                }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sn.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onDeleteSnippet(sn.id) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSnippetsDialog = false }) { Text("Close") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("JS Code Playground") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = { showSnippetsDialog = true }) {
                        Icon(Icons.Rounded.FolderOpen, "Saved snippets")
                    }
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Rounded.BookmarkAdd, "Save snippet")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = if (isFullscreen) 6.dp else 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isFullscreen) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BUILTIN_EXAMPLES.forEach { (label, code) ->
                        FilterChip(
                            selected = editorValue.text == code,
                            onClick = {
                                editorValue = TextFieldValue(code)
                                result = null
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }

            JsCodeEditor(
                value = editorValue,
                onValueChange = { editorValue = it },
                fontSizeSp = prefs.editorFontSizeSp,
                tabSpaces = prefs.editorTabSpaces,
                autoCloseBrackets = prefs.autoCloseBrackets,
                isRunning = isRunning,
                isFullscreen = isFullscreen,
                onRun = ::runCode,
                onStop = { engine.stopActiveExecution() },
                onReset = {
                    editorValue = TextFieldValue(defaultCode)
                    result = null
                },
                onToggleFullscreen = { isFullscreen = !isFullscreen },
                minHeightDp = 240,
                modifier = if (isFullscreen) Modifier.weight(1f) else Modifier
            )

            OutputConsole(
                result = result,
                isRunning = isRunning,
                onClear = { result = null },
                onExplainError = { err -> onAskTutor(err, editorValue.text) }
            )

            if (!isFullscreen) {
                JsCard(padding = 12.dp) {
                    Text(
                        "Sandbox security: Runs offline in QuickJS (24 MB heap limit, 512 KB stack cap, ${prefs.executionTimeoutMs} ms timeout, zero network or app storage access).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
