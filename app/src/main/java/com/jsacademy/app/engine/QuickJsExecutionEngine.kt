package com.jsacademy.app.engine

import com.dokar.quickjs.ModuleContent
import com.dokar.quickjs.ModuleImportType
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.QuickJsException
import com.dokar.quickjs.QuickJsInterruptedException
import com.dokar.quickjs.binding.asyncFunction
import com.dokar.quickjs.binding.define
import com.dokar.quickjs.binding.function
import com.dokar.quickjs.moduleLoader
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeEvaluationResult
import com.jsacademy.app.domain.model.ConsoleEntry
import com.jsacademy.app.domain.model.ConsoleLevel
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.TestCaseResult
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.atomic.AtomicReference
import java.util.regex.Pattern

class QuickJsExecutionEngine(
    private val json: Json = Json { ignoreUnknownKeys = true }
) : CodeExecutionEngine {

    companion object {
        private const val MAX_MEMORY_BYTES = 24L * 1024L * 1024L // 24 MiB isolated heap
        private const val MAX_STACK_BYTES = 512L * 1024L // 512 KiB stack guard
        private const val MAX_CONSOLE_ENTRIES = 200
        private const val MAX_LINE_CHARS = 4000
        private const val MAX_CODE_CHARS = 100_000
        private val LINE_NUMBER_PATTERN = Pattern.compile(":(\\d+)(?::\\d+)?")

        private val SANDBOX_PRELUDE = """
            (function () {
              const __seenFormat = (val, depth, seen) => {
                if (val === undefined) return "undefined";
                if (val === null) return "null";
                const t = typeof val;
                if (t === "string") return depth === 0 ? val : JSON.stringify(val);
                if (t === "number") {
                  if (Object.is(val, -0)) return "-0";
                  if (Number.isNaN(val)) return "NaN";
                  if (!Number.isFinite(val)) return val > 0 ? "Infinity" : "-Infinity";
                  return String(val);
                }
                if (t === "boolean") return String(val);
                if (t === "bigint") return val.toString() + "n";
                if (t === "symbol") return val.toString();
                if (t === "function") return "[Function: " + (val.name || "anonymous") + "]";
                if (depth > 4) return Array.isArray(val) ? "[Array]" : "[Object]";
                if (val instanceof Error) return val.name + ": " + val.message;
                if (val instanceof Date) return Number.isNaN(val.getTime()) ? "Invalid Date" : val.toISOString();
                if (val instanceof RegExp) return val.toString();
                if (seen.has(val)) return "[Circular]";
                seen.add(val);
                try {
                  if (val instanceof Map) {
                    const items = [];
                    val.forEach((v, k) => items.push(__seenFormat(k, depth + 1, seen) + " => " + __seenFormat(v, depth + 1, seen)));
                    return "Map(" + val.size + ") { " + items.join(", ") + " }";
                  }
                  if (val instanceof Set) {
                    const items = [];
                    val.forEach((v) => items.push(__seenFormat(v, depth + 1, seen)));
                    return "Set(" + val.size + ") { " + items.join(", ") + " }";
                  }
                  if (Array.isArray(val)) {
                    const items = val.slice(0, 60).map((item) => __seenFormat(item, depth + 1, seen));
                    if (val.length > 60) items.push("... " + (val.length - 60) + " more");
                    return "[" + items.join(", ") + "]";
                  }
                  const keys = Object.keys(val);
                  const shown = keys.slice(0, 40).map((k) => k + ": " + __seenFormat(val[k], depth + 1, seen));
                  if (keys.length > 40) shown.push("... " + (keys.length - 40) + " more keys");
                  return "{ " + shown.join(", ") + " }";
                } finally {
                  seen.delete(val);
                }
              };

              globalThis.__jsaFormat = (val) => __seenFormat(val, 0, new WeakSet());
              globalThis.__jsaFormatArgs = (args) => args.map((a) => __seenFormat(a, 0, new WeakSet())).join(" ");

              const timers = new Map();
              let nextTimerId = 1;
              const labelTimes = new Map();

              globalThis.console = Object.freeze({
                log: (...args) => __jsaHost.emit("LOG", __jsaFormatArgs(args)),
                info: (...args) => __jsaHost.emit("INFO", __jsaFormatArgs(args)),
                debug: (...args) => __jsaHost.emit("DEBUG", __jsaFormatArgs(args)),
                warn: (...args) => __jsaHost.emit("WARN", __jsaFormatArgs(args)),
                error: (...args) => __jsaHost.emit("ERROR", __jsaFormatArgs(args)),
                clear: () => __jsaHost.clear(),
                assert: (cond, ...args) => {
                  if (!cond) {
                    const msg = args.length ? __jsaFormatArgs(args) : "Assertion failed";
                    __jsaHost.emit("ERROR", "Assertion failed: " + msg);
                  }
                },
                table: (data) => {
                  if (Array.isArray(data)) {
                    data.slice(0, 30).forEach((row, idx) => {
                      __jsaHost.emit("LOG", idx + " | " + __jsaFormat(row));
                    });
                  } else if (data && typeof data === "object") {
                    Object.entries(data).slice(0, 30).forEach(([k, v]) => {
                      __jsaHost.emit("LOG", k + " | " + __jsaFormat(v));
                    });
                  } else {
                    __jsaHost.emit("LOG", __jsaFormat(data));
                  }
                },
                time: (label = "default") => { labelTimes.set(String(label), Date.now()); },
                timeEnd: (label = "default") => {
                  const key = String(label);
                  const start = labelTimes.get(key);
                  if (start !== undefined) {
                    __jsaHost.emit("INFO", key + ": " + (Date.now() - start) + "ms");
                    labelTimes.delete(key);
                  }
                }
              });

              globalThis.setTimeout = (fn, ms = 0, ...args) => {
                if (typeof fn !== "function") throw new TypeError("setTimeout callback must be a function");
                const id = nextTimerId++;
                const delayMs = Math.max(0, Math.min(Number(ms) || 0, 1500));
                timers.set(id, true);
                __jsaDelay(delayMs).then(() => {
                  if (timers.has(id)) {
                    timers.delete(id);
                    try { fn(...args); } catch (e) { __jsaHost.emit("ERROR", __jsaFormat(e)); }
                  }
                });
                return id;
              };

              globalThis.clearTimeout = (id) => { timers.delete(id); };

              globalThis.setInterval = (fn, ms = 50, ...args) => {
                if (typeof fn !== "function") throw new TypeError("setInterval callback must be a function");
                const id = nextTimerId++;
                const delayMs = Math.max(10, Math.min(Number(ms) || 50, 1000));
                timers.set(id, true);
                let ticks = 0;
                const loop = () => {
                  if (!timers.has(id) || ticks >= 20) {
                    if (ticks >= 20) {
                      timers.delete(id);
                      __jsaHost.emit("WARN", "[Sandbox] setInterval stopped after 20 ticks.");
                    }
                    return;
                  }
                  ticks++;
                  __jsaDelay(delayMs).then(() => {
                    if (!timers.has(id)) return;
                    try { fn(...args); } catch (e) { __jsaHost.emit("ERROR", __jsaFormat(e)); timers.delete(id); return; }
                    loop();
                  });
                };
                loop();
                return id;
              };

              globalThis.clearInterval = (id) => { timers.delete(id); };

              globalThis.queueMicrotask = (fn) => {
                if (typeof fn !== "function") throw new TypeError("queueMicrotask callback must be a function");
                Promise.resolve().then(() => fn());
              };

              const createMemoryStorage = () => {
                const map = new Map();
                return Object.freeze({
                  getItem: (k) => map.has(String(k)) ? map.get(String(k)) : null,
                  setItem: (k, v) => { map.set(String(k), String(v)); },
                  removeItem: (k) => { map.delete(String(k)); },
                  clear: () => { map.clear(); },
                  key: (i) => Array.from(map.keys())[i] ?? null,
                  get length() { return map.size; }
                });
              };
              globalThis.localStorage = createMemoryStorage();
              globalThis.sessionStorage = createMemoryStorage();

              globalThis.fetch = () => Promise.reject(
                new Error("Network access is disabled in the offline QuickJS sandbox. Use mock JSON data for practice.")
              );
            })();
        """.trimIndent()
    }

    private val activeQuickJs = AtomicReference<QuickJs?>(null)
    private val activeJob = AtomicReference<Job?>(null)

    override fun stopActiveExecution() {
        activeQuickJs.get()?.let { qjs ->
            runCatching { qjs.interruptEvaluation() }
        }
        activeJob.get()?.cancel()
    }

    override suspend fun execute(
        code: String,
        timeoutMs: Long,
        asModule: Boolean,
        modules: Map<String, String>
    ): ExecutionResult = withContext(Dispatchers.Default) {
        if (code.length > MAX_CODE_CHARS) {
            return@withContext ExecutionResult(
                success = false,
                consoleEntries = emptyList(),
                errorMessage = "Script exceeds maximum allowed size of ${MAX_CODE_CHARS} characters.",
                errorType = "LimitError"
            )
        }

        val consoleEntries = mutableListOf<ConsoleEntry>()
        val safeTimeout = timeoutMs.coerceIn(300L, 5000L)
        val startNs = System.nanoTime()

        coroutineScope {
            val currentJob = coroutineContext[Job]
            activeJob.set(currentJob)
            val loader = if (modules.isNotEmpty()) {
                moduleLoader {
                    normalize { _, requested -> requested.removePrefix("./") }
                    load { name, type ->
                        if (type == ModuleImportType.Js) {
                            modules[name]?.let(ModuleContent::Source)
                                ?: modules["./$name"]?.let(ModuleContent::Source)
                        } else null
                    }
                }
            } else null

            val qjs = if (loader != null) {
                QuickJs.create(jobDispatcher = Dispatchers.Default, moduleLoader = loader)
            } else {
                QuickJs.create(jobDispatcher = Dispatchers.Default)
            }
            activeQuickJs.set(qjs)

            try {
                qjs.memoryLimit = MAX_MEMORY_BYTES
                qjs.maxStackSize = MAX_STACK_BYTES
                qjs.evaluationTimeoutMillis = safeTimeout

                installSandboxBindings(qjs, consoleEntries)
                qjs.evaluate<Any?>(SANDBOX_PRELUDE, filename = "sandbox_prelude.js")

                val shouldRunAsModule = asModule || QuickJs.detectModule(code)
                val rawResult: Any? = if (shouldRunAsModule) {
                    qjs.evaluate<Any?>(code, filename = "main.mjs", asModule = true)
                    null
                } else {
                    qjs.evaluate<Any?>(code, filename = "main.js", asModule = false)
                }

                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
                val formattedReturn = rawResult?.let { formatKotlinValue(it) }
                ExecutionResult(
                    success = true,
                    consoleEntries = consoleEntries.toList(),
                    returnValue = formattedReturn,
                    executionTimeMs = elapsedMs
                )
            } catch (e: QuickJsInterruptedException) {
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
                ExecutionResult(
                    success = false,
                    consoleEntries = consoleEntries.toList(),
                    errorMessage = "Execution stopped after ${safeTimeout}ms (timeout or manual stop). Check for infinite loops.",
                    errorType = "TimeoutError",
                    executionTimeMs = elapsedMs,
                    timedOut = true
                )
            } catch (e: CancellationException) {
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
                ExecutionResult(
                    success = false,
                    consoleEntries = consoleEntries.toList(),
                    errorMessage = "Execution stopped by user.",
                    errorType = "Cancelled",
                    executionTimeMs = elapsedMs,
                    cancelled = true
                )
            } catch (e: QuickJsException) {
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
                val rawMsg = e.message ?: "JavaScript error"
                val (errType, lineNo) = parseErrorMetadata(rawMsg)
                ExecutionResult(
                    success = false,
                    consoleEntries = consoleEntries.toList(),
                    errorMessage = cleanErrorMessage(rawMsg),
                    errorType = errType,
                    errorLine = lineNo,
                    executionTimeMs = elapsedMs
                )
            } catch (t: Throwable) {
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
                ExecutionResult(
                    success = false,
                    consoleEntries = consoleEntries.toList(),
                    errorMessage = t.message ?: "Unexpected runtime error",
                    errorType = "RuntimeError",
                    executionTimeMs = elapsedMs
                )
            } finally {
                activeQuickJs.compareAndSet(qjs, null)
                activeJob.compareAndSet(currentJob, null)
                runCatching { qjs.close() }
            }
        }
    }

    override suspend fun evaluateChallenge(
        studentCode: String,
        challenge: Challenge,
        timeoutMs: Long
    ): ChallengeEvaluationResult = withContext(Dispatchers.Default) {
        val safeTimeout = timeoutMs.coerceIn(500L, 5000L)
        val startNs = System.nanoTime()

        // Multiple-choice / output-prediction challenges validate against selected option
        if (challenge.options.isNotEmpty() && challenge.testCases.isEmpty()) {
            val matched = studentCode.trim() == challenge.correctOption.trim()
            return@withContext ChallengeEvaluationResult(
                allPassed = matched,
                results = listOf(
                    TestCaseResult(
                        testCaseId = "option_check",
                        description = "Selected answer check",
                        passed = matched,
                        expected = challenge.correctOption,
                        actual = studentCode.trim()
                    )
                ),
                consoleEntries = emptyList(),
                executionTimeMs = 1L
            )
        }

        val results = mutableListOf<TestCaseResult>()
        val consoleEntries = mutableListOf<ConsoleEntry>()

        for (tc in challenge.testCases) {
            if (tc.isStdoutMatch) {
                val exec = execute(studentCode, timeoutMs = safeTimeout)
                if (consoleEntries.isEmpty()) consoleEntries.addAll(exec.consoleEntries)
                if (!exec.success) {
                    return@withContext ChallengeEvaluationResult(
                        allPassed = false,
                        results = listOf(
                            TestCaseResult(
                                testCaseId = tc.id,
                                description = tc.description,
                                passed = false,
                                expected = tc.expectedOutput,
                                actual = exec.errorMessage ?: "Error",
                                errorMessage = exec.errorMessage
                            )
                        ),
                        consoleEntries = consoleEntries,
                        executionTimeMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L),
                        fatalError = exec.errorMessage,
                        timedOut = exec.timedOut
                    )
                }
                val actualStdout = exec.consoleEntries
                    .filter { it.level == ConsoleLevel.LOG || it.level == ConsoleLevel.INFO }
                    .joinToString("\n") { it.text }
                    .trim()
                val expectedNorm = normalizeText(tc.expectedOutput)
                val actualNorm = normalizeText(actualStdout)
                results.add(
                    TestCaseResult(
                        testCaseId = tc.id,
                        description = tc.description,
                        passed = actualNorm == expectedNorm,
                        expected = tc.expectedOutput.trim(),
                        actual = actualStdout.ifEmpty { "(no output)" }
                    )
                )
            } else {
                val wrappedScript = buildString {
                    appendLine(studentCode)
                    appendLine()
                    appendLine("const __tcResult = (() => {")
                    appendLine(buildTestReturnBody(tc.testScript))
                    appendLine("})();")
                    appendLine("console.log(__jsaFormat(__tcResult));")
                }
                val exec = execute(wrappedScript, timeoutMs = safeTimeout)
                if (tc == challenge.testCases.first() && consoleEntries.isEmpty()) {
                    // Preserve user stdout excluding final __tcResult print if possible
                    consoleEntries.addAll(exec.consoleEntries.dropLast(if (exec.success) 1 else 0))
                }
                if (!exec.success) {
                    results.add(
                        TestCaseResult(
                            testCaseId = tc.id,
                            description = tc.description,
                            passed = false,
                            expected = tc.expectedOutput.trim(),
                            actual = exec.errorMessage ?: "Error",
                            errorMessage = exec.errorMessage
                        )
                    )
                    if (exec.timedOut) {
                        return@withContext ChallengeEvaluationResult(
                            allPassed = false,
                            results = results,
                            consoleEntries = consoleEntries,
                            executionTimeMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L),
                            fatalError = exec.errorMessage,
                            timedOut = true
                        )
                    }
                } else {
                    val actual = exec.consoleEntries.lastOrNull()?.text?.trim().orEmpty()
                    val expected = tc.expectedOutput.trim()
                    results.add(
                        TestCaseResult(
                            testCaseId = tc.id,
                            description = tc.description,
                            passed = normalizeText(actual) == normalizeText(expected),
                            expected = expected,
                            actual = actual.ifEmpty { "undefined" }
                        )
                    )
                }
            }
        }

        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
        ChallengeEvaluationResult(
            allPassed = results.isNotEmpty() && results.all { it.passed },
            results = results,
            consoleEntries = consoleEntries,
            executionTimeMs = elapsedMs
        )
    }

    private fun installSandboxBindings(qjs: QuickJs, consoleEntries: MutableList<ConsoleEntry>) {
        qjs.define("__jsaHost") {
            function("emit") { args ->
                synchronized(consoleEntries) {
                    if (consoleEntries.size < MAX_CONSOLE_ENTRIES) {
                        val levelStr = args.getOrNull(0)?.toString() ?: "LOG"
                        val level = runCatching { ConsoleLevel.valueOf(levelStr) }.getOrDefault(ConsoleLevel.LOG)
                        val rawText = args.getOrNull(1)?.toString() ?: ""
                        val clipped = if (rawText.length > MAX_LINE_CHARS) {
                            rawText.take(MAX_LINE_CHARS) + " ... (truncated)"
                        } else rawText
                        consoleEntries.add(ConsoleEntry(level, clipped, System.currentTimeMillis()))
                    } else if (consoleEntries.size == MAX_CONSOLE_ENTRIES) {
                        consoleEntries.add(
                            ConsoleEntry(
                                ConsoleLevel.WARN,
                                "[Sandbox] Console output limit reached ($MAX_CONSOLE_ENTRIES lines).",
                                System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
            function("clear") { _ ->
                synchronized(consoleEntries) {
                    consoleEntries.clear()
                }
            }
        }

        qjs.asyncFunction("__jsaDelay") { args ->
            val ms = when (val raw = args.firstOrNull()) {
                is Number -> raw.toLong()
                else -> 0L
            }.coerceIn(0L, 1500L)
            delay(ms)
        }
    }

    private fun normalizeText(text: String): String {
        return text.replace("\r\n", "\n")
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .trim()
    }

    private fun formatKotlinValue(value: Any): String = when (value) {
        is String -> value
        is List<*> -> "[${value.joinToString(", ") { it?.let(::formatKotlinValue) ?: "null" }}]"
        is Map<*, *> -> "{ ${value.entries.joinToString(", ") { "${it.key}: ${it.value?.let(::formatKotlinValue) ?: "null"}" }} }"
        else -> value.toString()
    }

    private fun parseErrorMetadata(message: String): Pair<String, Int?> {
        val type = when {
            message.contains("SyntaxError") -> "SyntaxError"
            message.contains("ReferenceError") -> "ReferenceError"
            message.contains("TypeError") -> "TypeError"
            message.contains("RangeError") -> "RangeError"
            message.contains("URIError") -> "URIError"
            message.contains("OutOfMemory") || message.contains("out of memory", ignoreCase = true) -> "MemoryLimitError"
            message.contains("stack overflow", ignoreCase = true) -> "StackOverflowError"
            else -> "Error"
        }
        val matcher = LINE_NUMBER_PATTERN.matcher(message)
        val line = if (matcher.find()) matcher.group(1)?.toIntOrNull() else null
        return type to line
    }

    private fun cleanErrorMessage(raw: String): String {
        return raw.lines()
            .filterNot { it.contains("sandbox_prelude.js") }
            .joinToString("\n")
            .trim()
            .ifBlank { raw }
    }

    private fun buildTestReturnBody(rawScript: String): String {
        val statements = splitTopLevelStatements(rawScript.trim())
        if (statements.isEmpty()) return "  return undefined;"
        if (statements.size == 1) return "  return (${statements.first()});"
        val setup = statements.dropLast(1).joinToString("\n") { "  $it;" }
        val finalExpr = statements.last()
        return "$setup\n  return ($finalExpr);"
    }

    private fun splitTopLevelStatements(script: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var paren = 0
        var brace = 0
        var bracket = 0
        var quote: Char? = null
        var i = 0
        while (i < script.length) {
            val ch = script[i]
            if (quote != null) {
                current.append(ch)
                if (ch == '\\' && i + 1 < script.length) {
                    current.append(script[i + 1])
                    i += 2
                    continue
                }
                if (ch == quote) quote = null
                i++
                continue
            }
            when (ch) {
                '\'', '"', '`' -> {
                    quote = ch
                    current.append(ch)
                }
                '(' -> { paren++; current.append(ch) }
                ')' -> { if (paren > 0) paren--; current.append(ch) }
                '{' -> { brace++; current.append(ch) }
                '}' -> { if (brace > 0) brace--; current.append(ch) }
                '[' -> { bracket++; current.append(ch) }
                ']' -> { if (bracket > 0) bracket--; current.append(ch) }
                ';' -> if (paren == 0 && brace == 0 && bracket == 0) {
                    val part = current.toString().trim()
                    if (part.isNotEmpty()) result.add(part)
                    current.setLength(0)
                } else {
                    current.append(ch)
                }
                else -> current.append(ch)
            }
            i++
        }
        val tail = current.toString().trim()
        if (tail.isNotEmpty()) result.add(tail)
        return result
    }
}
