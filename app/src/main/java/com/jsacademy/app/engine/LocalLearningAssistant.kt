package com.jsacademy.app.engine

import com.jsacademy.app.domain.model.AssistantMessage
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.repository.AssistantService
import com.jsacademy.app.domain.repository.CurriculumRepository
import com.jsacademy.app.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Offline-first JavaScript Learning Assistant.
 * Never embeds API keys in the APK. Optionally forwards requests to a learner-configured
 * HTTPS backend proxy when explicitly enabled in Settings.
 */
class LocalLearningAssistant(
    private val curriculumRepository: CurriculumRepository,
    private val progressRepository: ProgressRepository,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AssistantService {

    private data class ConceptHelp(
        val keywords: List<String>,
        val explanation: String,
        val codeExample: String,
        val lessonId: String?
    )

    private val conceptKnowledge = listOf(
        ConceptHelp(
            keywords = listOf("closure", "closures", "lexical"),
            explanation = "A closure happens when an inner function remembers variables from the outer function where it was created—even after the outer function has finished running.\n\nThink of it like a backpack: the inner function carries the variables it needs wherever it goes.",
            codeExample = "function makeCounter() {\n  let count = 0;\n  return () => ++count;\n}\nconst next = makeCounter();\nconsole.log(next()); // 1\nconsole.log(next()); // 2",
            lessonId = "m10_l1"
        ),
        ConceptHelp(
            keywords = listOf("promise", "promises", "async", "await", "asynchronous"),
            explanation = "A Promise represents a value that will arrive later (pending -> fulfilled or rejected). `async`/`await` lets you write asynchronous Promise code that reads cleanly from top to bottom.\n\nAlways wrap `await` inside `try { ... } catch (err) { ... }` to handle errors safely.",
            codeExample = "async function loadGreeting() {\n  const message = await Promise.resolve(\"Hello async!\");\n  console.log(message);\n}\nloadGreeting();",
            lessonId = "m13_l2"
        ),
        ConceptHelp(
            keywords = listOf("hoisting", "tdz", "temporal dead zone"),
            explanation = "Before running code, JS registers declarations in memory:\n• Function declarations are hoisted completely (callable before their line).\n• `var` is hoisted and initialized to `undefined`.\n• `let` and `const` are hoisted into the Temporal Dead Zone (TDZ) and throw a ReferenceError if used before declaration.",
            codeExample = "console.log(sayHi()); // Works!\nfunction sayHi() { return \"Hi!\"; }\n// console.log(x); // ReferenceError (TDZ)\nlet x = 10;",
            lessonId = "m10_l2"
        ),
        ConceptHelp(
            keywords = listOf("this", "bind", "call", "apply"),
            explanation = "`this` refers to the object executing the function:\n• Inside an object method: the object before the dot.\n• Inside an arrow function: inherits `this` from its surrounding scope.\n• Use `.call()`, `.apply()`, or `.bind()` to control `this` explicitly.",
            codeExample = "const user = { name: \"Asha\", greet() { console.log(\"Hi, \" + this.name); } };\nuser.greet(); // Hi, Asha\nconst detached = user.greet.bind(user);\ndetached(); // Hi, Asha",
            lessonId = "m9_l2"
        ),
        ConceptHelp(
            keywords = listOf("map", "filter", "reduce"),
            explanation = "These three array methods avoid manual loops and keep data immutable:\n• `map`: transforms every item into a new array of the same length.\n• `filter`: keeps only items matching a condition.\n• `reduce`: combines all items into a single value (sum, object, count).",
            codeExample = "const nums = [1, 2, 3, 4];\nconst evenSquares = nums\n  .filter(n => n % 2 === 0)\n  .map(n => n * n);\nconst sum = evenSquares.reduce((acc, n) => acc + n, 0);\nconsole.log(evenSquares, sum); // [4, 16] 20",
            lessonId = "m7_l2"
        ),
        ConceptHelp(
            keywords = listOf("var", "let", "const", "variable"),
            explanation = "Prefer `const` by default, use `let` only when you need to reassign a value, and avoid `var` in modern JavaScript because `var` ignores block `{}` scope and allows accidental redeclaration.",
            codeExample = "const app = \"JS Academy\"; // Cannot reassign\nlet score = 0;\nscore += 10; // OK\nconsole.log(app, score);",
            lessonId = "m2_l1"
        ),
        ConceptHelp(
            keywords = listOf("event loop", "microtask", "macrotask"),
            explanation = "JavaScript runs on a single call stack. When the stack empties, the Event Loop runs:\n1. ALL microtasks first (`Promise.then`, `queueMicrotask`).\n2. Then one macrotask (`setTimeout`, `setInterval`, I/O).\nThat is why resolved Promises run before `setTimeout(..., 0)`!",
            codeExample = "console.log(\"1: sync\");\nsetTimeout(() => console.log(\"3: macrotask\"), 0);\nPromise.resolve().then(() => console.log(\"2: microtask\"));",
            lessonId = "m13_l3"
        ),
        ConceptHelp(
            keywords = listOf("prototype", "class", "inheritance", "oop"),
            explanation = "JavaScript uses prototypal inheritance under the hood. ES6 `class` syntax is a cleaner way to define constructors, methods, getters/setters, and `extends` inheritance on top of prototype chains.",
            codeExample = "class Animal {\n  constructor(name) { this.name = name; }\n  speak() { return `\${this.name} makes a sound`; }\n}\nclass Dog extends Animal {\n  speak() { return `\${this.name} barks`; }\n}\nconsole.log(new Dog(\"Nova\").speak());",
            lessonId = "m16_l1"
        ),
        ConceptHelp(
            keywords = listOf("dom", "queryselector", "event", "bubbling", "delegation"),
            explanation = "The DOM (Document Object Model) is the browser's tree representation of HTML. Use `document.querySelector()` to pick elements and `addEventListener()` to react to user actions. Remember: DOM APIs run in browsers, not in pure Node.js or QuickJS!",
            codeExample = "// Browser DOM example:\n// const btn = document.querySelector('#save');\n// btn.addEventListener('click', () => console.log('Saved!'));",
            lessonId = "m11_l1"
        ),
        ConceptHelp(
            keywords = listOf("destructuring", "spread", "rest"),
            explanation = "Destructuring unpacks values from arrays or objects cleanly. Spread (`...`) copies/expands elements, while Rest (`...`) collects remaining parameters or properties into one array/object.",
            codeExample = "const user = { name: \"Dev\", level: 3, city: \"Pune\" };\nconst { name, ...rest } = user;\nconsole.log(name, rest);",
            lessonId = "m15_l1"
        ),
        ConceptHelp(
            keywords = listOf("==", "===", "equality", "coercion", "truthy", "falsy"),
            explanation = "Always prefer strict equality (`===` and `!==`). Loose equality (`==`) triggers implicit type coercion (e.g. `'5' == 5` is `true`, `'' == 0` is `true`), which causes subtle bugs. The 7 falsy values are: `false`, `0`, `-0`, `0n`, `\"\"`, `null`, `undefined`, and `NaN`.",
            codeExample = "console.log(\"5\" == 5);  // true (coerced)\nconsole.log(\"5\" === 5); // false (strict)",
            lessonId = "m3_l1"
        ),
        ConceptHelp(
            keywords = listOf("generator", "yield", "iterator", "symbol", "proxy"),
            explanation = "Generators (`function*`) pause and resume execution with `yield`, making lazy sequences simple. `Symbol` creates unique property keys. `Proxy` intercepts operations like `get`/`set` on an object for validation or logging.",
            codeExample = "function* ids() {\n  let n = 1;\n  while (true) yield n++;\n}\nconst gen = ids();\nconsole.log(gen.next().value, gen.next().value); // 1 2",
            lessonId = "m19_l2"
        )
    )

    override suspend fun respond(
        userPrompt: String,
        codeContext: String,
        errorContext: String,
        endpointUrl: String
    ): AssistantMessage = withContext(Dispatchers.Default) {
        val trimmedEndpoint = endpointUrl.trim()
        if (trimmedEndpoint.startsWith("https://")) {
            val remote = tryRemoteAssistant(trimmedEndpoint, userPrompt, codeContext, errorContext)
            if (remote != null) return@withContext remote
        }

        val lower = userPrompt.lowercase()
        val combinedError = if (errorContext.isNotBlank()) errorContext else if (
            lower.contains("error") || lower.contains("undefined") || lower.contains("not a function") ||
            lower.contains("unexpected token") || lower.contains("referenceerror") || lower.contains("typeerror")
        ) userPrompt else ""

        // 1. Next lesson recommendation
        if (lower.contains("next lesson") || lower.contains("what should i learn") || lower.contains("recommend")) {
            val next = findRecommendedLesson()
            if (next != null) {
                return@withContext AssistantMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "Based on your current progress, your best next step is **${next.title}**.\n\n${next.subtitle}\n\nTap below to jump right in!",
                    suggestedLessonId = next.id,
                    sourceLabel = "Local Tutor • Progress",
                    timestampEpochMs = System.currentTimeMillis()
                )
            }
        }

        // 2. Extra practice question generator
        if (lower.contains("practice") || lower.contains("quiz me") || lower.contains("extra question")) {
            return@withContext generatePracticePrompt(lower)
        }

        // 3. Error explanation
        if (combinedError.isNotBlank() && (lower.contains("error") || lower.contains("fix") || lower.contains("why did") || errorContext.isNotBlank())) {
            val errorReply = explainError(combinedError)
            return@withContext AssistantMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = errorReply.first,
                codeSnippet = errorReply.second,
                sourceLabel = "Local Tutor • Debugger",
                timestampEpochMs = System.currentTimeMillis()
            )
        }

        // 4. Line-by-line code explainer
        if (codeContext.isNotBlank() || lower.contains("explain code") || lower.contains("line by line")) {
            val targetCode = codeContext.ifBlank { extractCodeBlock(userPrompt) }
            if (targetCode.isNotBlank()) {
                return@withContext AssistantMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = explainCodeLineByLine(targetCode),
                    codeSnippet = targetCode,
                    sourceLabel = "Local Tutor • Code Analyzer",
                    timestampEpochMs = System.currentTimeMillis()
                )
            }
        }

        // 5. Concept knowledge lookup
        val match = conceptKnowledge.firstOrNull { concept ->
            concept.keywords.any { kw -> lower.contains(kw) }
        }
        if (match != null) {
            return@withContext AssistantMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = match.explanation,
                codeSnippet = match.codeExample,
                suggestedLessonId = match.lessonId,
                sourceLabel = "Local Tutor • Offline KB",
                timestampEpochMs = System.currentTimeMillis()
            )
        }

        // 6. Smart fallback searching curriculum titles
        val allLessons = curriculumRepository.getAllLessons()
        val matchedLesson = allLessons.firstOrNull { lesson ->
            val words = lower.split(Regex("\\s+")).filter { it.length >= 4 }
            words.any { w -> lesson.title.lowercase().contains(w) || lesson.subtitle.lowercase().contains(w) }
        }

        if (matchedLesson != null) {
            return@withContext AssistantMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "Here's a quick summary of **${matchedLesson.title}**:\n\n${matchedLesson.simpleExplanation}",
                codeSnippet = matchedLesson.codeExample.code,
                suggestedLessonId = matchedLesson.id,
                sourceLabel = "Local Tutor • Curriculum",
                timestampEpochMs = System.currentTimeMillis()
            )
        }

        AssistantMessage(
            id = UUID.randomUUID().toString(),
            isUser = false,
            text = "I'm running completely offline as your JS Academy tutor! Try asking me:\n• \"Explain closures\"\n• \"Why am I getting TypeError: not a function?\"\n• \"Quiz me on arrays\"\n• \"What should I learn next?\"\n• Or paste JavaScript code and ask me to explain it line by line.\n\n(Optional: You can also attach your own HTTPS backend in Settings if you want cloud AI responses.)",
            sourceLabel = "Local Tutor",
            timestampEpochMs = System.currentTimeMillis()
        )
    }

    fun explainError(errorMsg: String): Pair<String, String> {
        val lower = errorMsg.lowercase()
        return when {
            lower.contains("is not defined") ->
                "ReferenceError: You used a variable or function name before declaring it, or misspelled it (JavaScript is case-sensitive: `myVar` != `myvar`).\n\nChecklist:\n1. Check spelling and capitalization.\n2. Declare it with `let` or `const` above where you use it.\n3. Confirm it isn't trapped inside another block `{}` or function scope." to
                    "const userName = \"Sam\"; // Declare first\nconsole.log(userName);  // Exact case"
            lower.contains("is not a function") ->
                "TypeError: You tried to call something with `()` that isn't a function (often `undefined`, a number, or a typo in a method name like `arr.pushing()`)." to
                    "const items = [1, 2];\nif (typeof items.push === \"function\") {\n  items.push(3);\n}\nconsole.log(items);"
            lower.contains("cannot read propert") ->
                "TypeError: You tried to read a property on `null` or `undefined`. Use optional chaining (`?.`) or check that the value exists first." to
                    "const user = null;\nconsole.log(user?.profile?.name ?? \"Guest\");"
            lower.contains("assignment to constant") ->
                "TypeError: You tried to reassign a `const` variable. If the binding must change later, declare it with `let`. (Note: mutating an object/array inside `const` is allowed.)" to
                    "let count = 0;\ncount = 1; // Use let for reassignment"
            lower.contains("unexpected token") || lower.contains("syntaxerror") ->
                "SyntaxError: JavaScript couldn't parse your code. Look right before the reported line for a missing `}`, `)`, `]`, comma, or unclosed quote." to
                    "const greet = (name) => {\n  return `Hello, \${name}!`;\n};"
            lower.contains("maximum call stack") || lower.contains("stack overflow") ->
                "RangeError / Stack Overflow: A recursive function kept calling itself without hitting a base case. Always add a stopping condition first!" to
                    "function countdown(n) {\n  if (n <= 0) return; // Base case!\n  console.log(n);\n  countdown(n - 1);\n}"
            lower.contains("timeout") || lower.contains("infinite") ->
                "Timeout: Your script ran longer than the sandbox limit—usually an infinite loop like `while (true)` or a loop variable that never advances." to
                    "let i = 0;\nwhile (i < 5) {\n  console.log(i);\n  i++; // Always update loop state!\n}"
            else ->
                "Read the error type (`ReferenceError`, `TypeError`, `SyntaxError`) and line number first. Inspect the value of variables right before that line with `console.log()`." to
                    "console.log(\"Debug value:\", typeof value, value);"
        }
    }

    fun explainCodeLineByLine(code: String): String {
        val lines = code.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(18)

        val explanations = lines.mapIndexed { idx, line ->
            val desc = when {
                line.startsWith("//") -> "Comment — ignored by JS, written for humans."
                line.startsWith("const ") -> "Declares a block-scoped constant binding that cannot be reassigned."
                line.startsWith("let ") -> "Declares a block-scoped variable that can be reassigned later."
                line.startsWith("var ") -> "Legacy function-scoped variable (prefer `let` or `const` in modern JS)."
                line.startsWith("async function") -> "Declares an async function that always returns a Promise."
                line.startsWith("function ") -> "Declares a reusable named function."
                line.startsWith("class ") -> "Defines a class blueprint (syntactic sugar over prototypes)."
                line.startsWith("return ") -> "Stops the function and sends a value back to the caller."
                line.startsWith("if ") || line.startsWith("if(") -> "Runs the following block only when its condition is truthy."
                line.startsWith("else") -> "Fallback branch executed when the previous `if` condition was falsy."
                line.startsWith("for ") || line.startsWith("for(") -> "Starts a loop repeating across items or a counter."
                line.startsWith("while ") || line.startsWith("while(") -> "Repeats its block as long as the condition stays truthy."
                line.startsWith("try") -> "Begins a protected block to catch runtime errors safely."
                line.startsWith("catch") -> "Handles any error thrown inside the matching `try` block."
                line.contains("console.log(") -> "Prints values to the output console for inspection."
                line.contains("=>") -> "Arrow function expression (concise syntax with lexical `this`)."
                line.contains("await ") -> "Pauses this async function until the Promise resolves or rejects."
                line == "}" || line == "});" || line == "};" -> "Closes the current block or function body."
                else -> "Evaluates an expression or calls a method."
            }
            "${idx + 1}. `$line` → $desc"
        }
        return "Here is a line-by-line breakdown:\n\n" + explanations.joinToString("\n")
    }

    private fun generatePracticePrompt(lower: String): AssistantMessage {
        val prompts = listOf(
            "Mini Challenge (Arrays): Write a function `doubleEvens(nums)` that returns a new array containing only even numbers doubled.\n\nTry it on `[1, 2, 3, 4, 5, 6]` -> expected `[4, 8, 12]`." to
                "function doubleEvens(nums) {\n  // Hint: combine .filter() and .map()\n}\nconsole.log(doubleEvens([1, 2, 3, 4, 5, 6]));",
            "Mini Challenge (Strings): Write `countVowels(str)` that counts how many vowels (`a, e, i, o, u`) appear in a string (case-insensitive).\n\nTest on `\"JS Academy\"` -> expected `3`." to
                "function countVowels(str) {\n  // Hint: lowercase and loop through characters\n}\nconsole.log(countVowels(\"JS Academy\"));",
            "Mini Challenge (Closures): Build `makeMultiplier(factor)` returning a function that multiplies its input by `factor`.\n\n`const triple = makeMultiplier(3); triple(7)` -> expected `21`." to
                "function makeMultiplier(factor) {\n  // Return an arrow function\n}\nconst triple = makeMultiplier(3);\nconsole.log(triple(7));",
            "Mini Challenge (Objects): Write `invertObject(obj)` that swaps keys and values.\n\n`invertObject({ a: \"1\", b: \"2\" })` -> `{ \"1\": \"a\", \"2\": \"b\" }`." to
                "function invertObject(obj) {\n  // Hint: Object.entries() or Object.fromEntries()\n}\nconsole.log(invertObject({ a: \"1\", b: \"2\" }));"
        )
        val picked = when {
            lower.contains("string") -> prompts[1]
            lower.contains("closure") -> prompts[2]
            lower.contains("object") -> prompts[3]
            else -> prompts[(System.currentTimeMillis() / 1000L).toInt().mod(prompts.size)]
        }
        return AssistantMessage(
            id = UUID.randomUUID().toString(),
            isUser = false,
            text = picked.first,
            codeSnippet = picked.second,
            sourceLabel = "Local Tutor • Practice",
            timestampEpochMs = System.currentTimeMillis()
        )
    }

    private suspend fun findRecommendedLesson(): Lesson? {
        val modules = curriculumRepository.getAllModules()
        val progress = progressRepository.observeLessonProgress().first()
        for (mod in modules.sortedBy { it.number }) {
            for (lesson in mod.lessons.sortedBy { it.orderIndex }) {
                if (progress[lesson.id]?.completed != true) {
                    return lesson
                }
            }
        }
        return modules.firstOrNull()?.lessons?.firstOrNull()
    }

    private fun extractCodeBlock(text: String): String {
        val regex = Regex("```(?:js|javascript)?\\s*([\\s\\S]*?)```")
        return regex.find(text)?.groupValues?.get(1)?.trim().orEmpty()
    }

    private suspend fun tryRemoteAssistant(
        endpointUrl: String,
        prompt: String,
        code: String,
        error: String
    ): AssistantMessage? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            val body = buildJsonObject {
                put("prompt", prompt)
                put("code", code)
                put("error", error)
            }.toString()
            conn.outputStream.bufferedWriter().use { it.write(body) }
            if (conn.responseCode in 200..299) {
                val resp = conn.inputStream.bufferedReader().use { it.readText() }
                val obj = json.parseToJsonElement(resp).jsonObject
                val reply = obj["reply"]?.jsonPrimitive?.content ?: return@runCatching null
                val snippet = obj["code"]?.jsonPrimitive?.content.orEmpty()
                AssistantMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply,
                    codeSnippet = snippet,
                    sourceLabel = "Custom HTTPS Backend",
                    timestampEpochMs = System.currentTimeMillis()
                )
            } else null
        }.getOrNull()
    }
}
