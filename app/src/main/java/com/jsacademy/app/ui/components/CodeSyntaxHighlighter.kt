package com.jsacademy.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.jsacademy.app.ui.theme.SyntaxColors

object JsSyntaxHighlighter {

    private val KEYWORDS = setOf(
        "const", "let", "var", "function", "return", "if", "else", "for", "while", "do",
        "switch", "case", "default", "break", "continue", "try", "catch", "finally",
        "throw", "new", "class", "extends", "super", "this", "static", "get", "set",
        "async", "await", "import", "export", "from", "as", "of", "in", "typeof",
        "instanceof", "delete", "void", "yield", "debugger"
    )

    private val LITERALS = setOf("true", "false", "null", "undefined", "NaN", "Infinity")

    private val BUILT_INS = setOf(
        "console", "Math", "JSON", "Object", "Array", "String", "Number", "Boolean",
        "Promise", "Map", "Set", "WeakMap", "WeakSet", "Symbol", "BigInt", "Date",
        "RegExp", "Error", "TypeError", "ReferenceError", "SyntaxError", "RangeError",
        "Proxy", "Reflect", "setTimeout", "clearTimeout", "setInterval", "clearInterval",
        "queueMicrotask", "fetch", "parseInt", "parseFloat", "document", "window",
        "localStorage", "sessionStorage", "navigator", "process", "globalThis"
    )

    fun highlight(code: String, colors: SyntaxColors): AnnotatedString = buildAnnotatedString {
        append(code)
        val n = code.length
        var i = 0
        while (i < n) {
            val ch = code[i]

            // Single-line comment
            if (ch == '/' && i + 1 < n && code[i + 1] == '/') {
                val start = i
                while (i < n && code[i] != '\n') i++
                addStyle(SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic), start, i)
                continue
            }

            // Multi-line comment
            if (ch == '/' && i + 1 < n && code[i + 1] == '*') {
                val start = i
                i += 2
                while (i + 1 < n && !(code[i] == '*' && code[i + 1] == '/')) i++
                i = (i + 2).coerceAtMost(n)
                addStyle(SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic), start, i)
                continue
            }

            // Strings ('...', "...", `...`)
            if (ch == '\'' || ch == '"' || ch == '`') {
                val quote = ch
                val start = i
                i++
                while (i < n) {
                    val c = code[i]
                    if (c == '\\' && i + 1 < n) {
                        i += 2
                        continue
                    }
                    if (c == quote) {
                        i++
                        break
                    }
                    if (quote != '`' && c == '\n') break
                    i++
                }
                addStyle(SpanStyle(color = colors.string), start, i)
                continue
            }

            // Numbers
            if (ch.isDigit()) {
                val start = i
                while (i < n && (code[i].isLetterOrDigit() || code[i] == '.' || code[i] == '_')) i++
                addStyle(SpanStyle(color = colors.number), start, i)
                continue
            }

            // Identifiers / Keywords / Built-ins / Functions
            if (ch.isLetter() || ch == '_' || ch == '$' || ch == '#') {
                val start = i
                i++
                while (i < n && (code[i].isLetterOrDigit() || code[i] == '_' || code[i] == '$')) i++
                val token = code.substring(start, i)
                val nextChar = code.drop(i).firstOrNull { !it.isWhitespace() || it == '\n' }
                when {
                    token in KEYWORDS -> addStyle(
                        SpanStyle(color = colors.keyword, fontWeight = FontWeight.SemiBold),
                        start, i
                    )
                    token in LITERALS -> addStyle(
                        SpanStyle(color = colors.booleanOrNull, fontWeight = FontWeight.Medium),
                        start, i
                    )
                    token in BUILT_INS -> addStyle(SpanStyle(color = colors.typeOrBuiltIn), start, i)
                    nextChar == '(' -> addStyle(SpanStyle(color = colors.function), start, i)
                    token.startsWith("#") -> addStyle(SpanStyle(color = colors.typeOrBuiltIn), start, i)
                    else -> addStyle(SpanStyle(color = colors.plain), start, i)
                }
                continue
            }

            // Operators / Punctuation
            if (ch in "+-*/%=!<>&|^~?:.,;()[]{}") {
                addStyle(SpanStyle(color = colors.operator), i, i + 1)
            }
            i++
        }
    }
}

class JsSyntaxVisualTransformation(
    private val colors: SyntaxColors
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = JsSyntaxHighlighter.highlight(text.text, colors),
            offsetMapping = OffsetMapping.Identity
        )
    }
}
