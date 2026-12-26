package com.jsacademy.app.ui.components

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jsacademy.app.domain.model.ConsoleLevel
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.RuntimeEnv
import com.jsacademy.app.ui.theme.JSCodeFontFamily
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import java.io.ByteArrayInputStream

@Composable
fun JsCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL,
    fontSizeSp: Int = 13,
    showLineNumbers: Boolean = true,
    onTryInPlayground: ((String) -> Unit)? = null
) {
    val syntax = JSAcademyThemeExtras.syntax
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val lines = remember(code) { code.trimEnd().lines() }
    val highlighted = remember(code, syntax) { JsSyntaxHighlighter.highlight(code.trimEnd(), syntax) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(syntax.background)
            .border(1.dp, syntax.border, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(syntax.gutterBackground)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Rounded.Code,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title ?: "JavaScript",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (runtimeEnv != RuntimeEnv.UNIVERSAL) {
                    RuntimeBadge(runtimeEnv)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onTryInPlayground != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onTryInPlayground(code) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Try",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "Run",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy code",
                        tint = if (copied) JSAcademyThemeExtras.semantic.success else syntax.lineNumber,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 10.dp)
        ) {
            if (showLineNumbers) {
                Column(
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    lines.forEachIndexed { idx, _ ->
                        Text(
                            text = "${idx + 1}",
                            style = TextStyle(
                                fontFamily = JSCodeFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.5f).sp,
                                color = syntax.lineNumber
                            ),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
            Text(
                text = highlighted,
                style = TextStyle(
                    fontFamily = JSCodeFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.5f).sp
                ),
                modifier = Modifier.padding(start = if (showLineNumbers) 0.dp else 12.dp, end = 16.dp)
            )
        }
    }
}

@Composable
fun JsCodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 14,
    tabSpaces: Int = 2,
    autoCloseBrackets: Boolean = true,
    isRunning: Boolean = false,
    onRun: (() -> Unit)? = null,
    onStop: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    onToggleFullscreen: (() -> Unit)? = null,
    isFullscreen: Boolean = false,
    minHeightDp: Int = 190
) {
    val syntax = JSAcademyThemeExtras.syntax
    val clipboard = LocalClipboardManager.current
    val transformation = remember(syntax) { JsSyntaxVisualTransformation(syntax) }
    val lines = remember(value.text) { value.text.split("\n") }
    val lineHeightSp = (fontSizeSp * 1.52f).sp

    fun handleSmartEdit(next: TextFieldValue): TextFieldValue {
        val oldText = value.text
        val newText = next.text
        if (newText.length == oldText.length + 1 && next.selection.collapsed) {
            val cursor = next.selection.start
            val inserted = newText[cursor - 1]
            // Auto-indent on Enter
            if (inserted == '\n') {
                val beforeNewline = newText.substring(0, cursor - 1)
                val prevLine = beforeNewline.substringAfterLast('\n')
                val leadingSpaces = prevLine.takeWhile { it == ' ' || it == '\t' }
                val trimmedPrev = prevLine.trimEnd()
                val extraIndent = if (trimmedPrev.endsWith("{") || trimmedPrev.endsWith("(") || trimmedPrev.endsWith("[")) {
                    " ".repeat(tabSpaces)
                } else ""
                val indent = leadingSpaces + extraIndent
                val updated = newText.substring(0, cursor) + indent + newText.substring(cursor)
                return TextFieldValue(updated, TextRange(cursor + indent.length))
            }
            // Auto-close brackets & quotes
            if (autoCloseBrackets) {
                val closing = when (inserted) {
                    '(' -> ')'
                    '{' -> '}'
                    '[' -> ']'
                    '"' -> '"'
                    '\'' -> '\''
                    '`' -> '`'
                    else -> null
                }
                if (closing != null) {
                    val afterChar = newText.getOrNull(cursor)
                    if (afterChar == null || afterChar.isWhitespace() || afterChar in "),;]}") {
                        val updated = newText.substring(0, cursor) + closing + newText.substring(cursor)
                        return TextFieldValue(updated, TextRange(cursor))
                    }
                }
            }
        }
        return next
    }

    fun insertSnippet(snippet: String, cursorBack: Int = 0) {
        val sel = value.selection
        val start = sel.min.coerceIn(0, value.text.length)
        val end = sel.max.coerceIn(start, value.text.length)
        val updated = value.text.substring(0, start) + snippet + value.text.substring(end)
        val nextCursor = (start + snippet.length - cursorBack).coerceIn(0, updated.length)
        onValueChange(TextFieldValue(updated, TextRange(nextCursor)))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(syntax.background)
            .border(1.dp, syntax.border, RoundedCornerShape(14.dp))
    ) {
        // Editor Header Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(syntax.gutterBackground)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { clipboard.setText(AnnotatedString(value.text)) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, "Copy", tint = syntax.lineNumber, modifier = Modifier.size(17.dp))
                }
                IconButton(
                    onClick = { onValueChange(TextFieldValue("")) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.Clear, "Clear", tint = syntax.lineNumber, modifier = Modifier.size(17.dp))
                }
                if (onReset != null) {
                    IconButton(onClick = onReset, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.RestartAlt, "Reset", tint = syntax.lineNumber, modifier = Modifier.size(18.dp))
                    }
                }
                if (onToggleFullscreen != null) {
                    IconButton(onClick = onToggleFullscreen, modifier = Modifier.size(32.dp)) {
                        Icon(
                            if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            "Fullscreen",
                            tint = syntax.lineNumber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (onRun != null) {
                if (isRunning && onStop != null) {
                    Button(
                        onClick = onStop,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JSAcademyThemeExtras.semantic.error,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Stop", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onRun,
                        enabled = !isRunning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JSAcademyThemeExtras.semantic.success,
                            contentColor = androidx.compose.ui.graphics.Color(0xFF041F0E)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Editable Code Canvas with synchronized line numbers
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullscreen) Modifier.weight(1f) else Modifier.heightIn(min = minHeightDp.dp, max = 380.dp))
                .verticalScroll(rememberScrollState())
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Column(
                    modifier = Modifier
                        .width(40.dp)
                        .padding(end = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    lines.forEachIndexed { idx, _ ->
                        Text(
                            text = "${idx + 1}",
                            style = TextStyle(
                                fontFamily = JSCodeFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = lineHeightSp,
                                color = syntax.lineNumber
                            ),
                            textAlign = TextAlign.End
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(end = 16.dp)
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = { onValueChange(handleSmartEdit(it)) },
                        visualTransformation = transformation,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                        textStyle = TextStyle(
                            fontFamily = JSCodeFontFamily,
                            fontSize = fontSizeSp.sp,
                            lineHeight = lineHeightSp,
                            color = syntax.plain
                        ),
                        modifier = Modifier.fillMaxWidth().width(640.dp)
                    )
                    if (value.text.isEmpty()) {
                        Text(
                            text = "// Write JavaScript here...",
                            style = TextStyle(
                                fontFamily = JSCodeFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = lineHeightSp,
                                color = syntax.comment
                            )
                        )
                    }
                }
            }
        }

        // Quick mobile symbol bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(syntax.gutterBackground)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val keys = listOf(
                "Tab" to { insertSnippet(" ".repeat(tabSpaces)) },
                "()" to { insertSnippet("()", 1) },
                "{}" to { insertSnippet("{}", 1) },
                "[]" to { insertSnippet("[]", 1) },
                "=>" to { insertSnippet(" => ") },
                ";" to { insertSnippet(";") },
                "===" to { insertSnippet(" === ") },
                "??" to { insertSnippet(" ?? ") },
                "const" to { insertSnippet("const ") },
                "let" to { insertSnippet("let ") },
                "log()" to { insertSnippet("console.log()", 1) }
            )
            keys.forEach { (label, action) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(onClick = action)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = JSCodeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun OutputConsole(
    result: ExecutionResult?,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
    onClear: (() -> Unit)? = null,
    onExplainError: ((String) -> Unit)? = null
) {
    val syntax = JSAcademyThemeExtras.syntax
    val semantic = JSAcademyThemeExtras.semantic

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(syntax.background)
            .border(
                1.dp,
                when {
                    result != null && !result.success -> semantic.error.copy(alpha = 0.6f)
                    else -> syntax.border
                },
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(syntax.gutterBackground)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Terminal, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Text("Console Output", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isRunning) {
                    Text("Running...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                } else if (result != null) {
                    Text(
                        text = "${result.executionTimeMs} ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (result.success) semantic.success else semantic.error
                    )
                }
                if (onClear != null && result != null) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear output",
                        tint = syntax.lineNumber,
                        modifier = Modifier.size(18.dp).clickable(onClick = onClear)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp, max = 220.dp)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when {
                isRunning -> Text(
                    "Executing in isolated QuickJS sandbox...",
                    style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 12.sp, color = syntax.comment)
                )
                result == null -> Text(
                    "Tap Run to execute your JavaScript code offline.",
                    style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 12.sp, color = syntax.comment)
                )
                else -> {
                    result.consoleEntries.forEach { entry ->
                        val color = when (entry.level) {
                            ConsoleLevel.ERROR -> syntax.consoleError
                            ConsoleLevel.WARN -> syntax.consoleWarn
                            ConsoleLevel.INFO -> syntax.consoleInfo
                            ConsoleLevel.DEBUG -> syntax.comment
                            ConsoleLevel.SYSTEM -> MaterialTheme.colorScheme.primary
                            ConsoleLevel.LOG -> syntax.consoleLog
                        }
                        val prefix = when (entry.level) {
                            ConsoleLevel.ERROR -> "✕ "
                            ConsoleLevel.WARN -> "⚠ "
                            ConsoleLevel.INFO -> "ℹ "
                            else -> "> "
                        }
                        Text(
                            text = "$prefix${entry.text}",
                            style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 13.sp, lineHeight = 19.sp, color = color)
                        )
                    }
                    if (!result.success && result.errorMessage != null) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(semantic.errorContainer)
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = semantic.error, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        append(result.errorType ?: "Error")
                                        if (result.errorLine != null) append(" (line ${result.errorLine})")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = result.errorMessage,
                                    style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 12.sp, color = syntax.consoleError)
                                )
                                if (onExplainError != null && !result.cancelled) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Ask Tutor to explain this error →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { onExplainError(result.errorMessage) }
                                    )
                                }
                            }
                        }
                    } else if (result.consoleEntries.isEmpty() && result.returnValue != null) {
                        Text(
                            text = "← ${result.returnValue}",
                            style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 13.sp, color = syntax.comment)
                        )
                    } else if (result.consoleEntries.isEmpty()) {
                        Text(
                            text = "Finished with no console output.",
                            style = TextStyle(fontFamily = JSCodeFontFamily, fontSize = 12.sp, color = syntax.comment)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sandboxed offline-only HTML/CSS/JS live preview dialog for Web/DOM projects.
 * Disables file access, content access, network loads, and JS-to-Android bridges.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlPreviewDialog(
    title: String,
    htmlContent: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Offline Sandboxed Web Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                    }
                }
                AndroidView(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = false
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.blockNetworkLoads = true
                            settings.blockNetworkImage = true
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.setSupportMultipleWindows(false)
                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val scheme = request?.url?.scheme?.lowercase()
                                    if (scheme == "data" || scheme == "about") return null
                                    return WebResourceResponse(
                                        "text/plain",
                                        "utf-8",
                                        403,
                                        "Blocked",
                                        emptyMap(),
                                        ByteArrayInputStream(ByteArray(0))
                                    )
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = true
                            }
                            loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    }
                )
            }
        }
    }
}
