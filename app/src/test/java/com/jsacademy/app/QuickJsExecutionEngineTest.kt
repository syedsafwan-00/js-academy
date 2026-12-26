package com.jsacademy.app

import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeCategory
import com.jsacademy.app.domain.model.ConsoleLevel
import com.jsacademy.app.domain.model.Difficulty
import com.jsacademy.app.domain.model.TestCase
import com.jsacademy.app.engine.QuickJsExecutionEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickJsExecutionEngineTest {

    private val engine = QuickJsExecutionEngine()

    @Test
    fun executesBasicJsAndFormatsConsole() = runBlocking {
        val res = engine.execute(
            """
            const nums = [1, 2, 3];
            console.log("Doubled:", nums.map(n => n * 2));
            console.warn("Careful");
            """.trimIndent()
        )
        assertTrue("Expected success: ${res.errorMessage}", res.success)
        assertEquals(2, res.consoleEntries.size)
        assertEquals("Doubled: [2, 4, 6]", res.consoleEntries[0].text)
        assertEquals(ConsoleLevel.WARN, res.consoleEntries[1].level)
    }

    @Test
    fun supportsModernEsFeaturesClassesGeneratorsProxy() = runBlocking {
        val res = engine.execute(
            """
            class Vault {
              #secret = 7;
              get value() { return this.#secret; }
            }
            function* gen() { yield 1; yield 2; yield 3; }
            const cfg = { zero: 0 };
            const p = new Proxy({ x: 10 }, { get: (t, k, r) => Reflect.get(t, k, r) });
            console.log(new Vault().value, [...gen()], cfg?.missing ?? "ok", cfg.zero ?? 9, p.x);
            """.trimIndent()
        )
        assertTrue("Expected success: ${res.errorMessage}", res.success)
        assertEquals("7 [1, 2, 3] ok 0 10", res.consoleEntries.single().text)
    }

    @Test
    fun preservesEventLoopMicrotaskBeforeMacrotaskOrder() = runBlocking {
        val res = engine.execute(
            """
            console.log("sync");
            setTimeout(() => console.log("macro"), 0);
            Promise.resolve().then(() => console.log("micro"));
            """.trimIndent(),
            timeoutMs = 2000L
        )
        assertTrue("Expected success: ${res.errorMessage}", res.success)
        assertEquals(listOf("sync", "micro", "macro"), res.consoleEntries.map { it.text })
    }

    @Test
    fun handlesSyntaxAndRuntimeErrorsGracefully() = runBlocking {
        val syntaxErr = engine.execute("const x = ;")
        assertFalse(syntaxErr.success)
        assertEquals("SyntaxError", syntaxErr.errorType)

        val refErr = engine.execute("console.log(notDeclaredVar);")
        assertFalse(refErr.success)
        assertEquals("ReferenceError", refErr.errorType)
    }

    @Test
    fun safelyStopsInfiniteLoopsViaTimeout() = runBlocking {
        val res = engine.execute("while (true) {}", timeoutMs = 450L)
        assertFalse(res.success)
        assertTrue("Expected timedOut=true, got: $res", res.timedOut)
    }

    @Test
    fun isolatesStateBetweenRunsAndBlocksFetch() = runBlocking {
        val first = engine.execute(
            """
            localStorage.setItem("token", "secret");
            globalThis.leakedVar = 123;
            console.log(localStorage.getItem("token"));
            """.trimIndent()
        )
        assertTrue(first.success)
        assertEquals("secret", first.consoleEntries.single().text)

        val second = engine.execute(
            """
            console.log(localStorage.getItem("token"), typeof globalThis.leakedVar);
            """.trimIndent()
        )
        assertTrue(second.success)
        assertEquals("null undefined", second.consoleEntries.single().text)

        val netBlocked = engine.execute(
            """
            (async () => {
              try {
                await fetch("https://example.com");
                console.log("UNEXPECTED");
              } catch (e) {
                console.log("BLOCKED");
              }
            })();
            """.trimIndent()
        )
        assertTrue(netBlocked.success)
        assertEquals("BLOCKED", netBlocked.consoleEntries.single().text)
    }

    @Test
    fun evaluatesChallengeTestCasesAccurately() = runBlocking {
        val challenge = Challenge(
            id = "test_add",
            title = "Add",
            difficulty = Difficulty.BEGINNER,
            category = ChallengeCategory.WRITE_CODE,
            xpReward = 50,
            problemStatement = "Add two numbers",
            exampleInput = "add(2, 3)",
            expectedOutput = "5",
            starterCode = "function add(a, b) {}",
            hints = emptyList(),
            testCases = listOf(
                TestCase("t1", "positive", "", "add(2, 3)", "5"),
                TestCase("t2", "negative", "", "add(-2, 5)", "3")
            ),
            solutionCode = "function add(a, b) { return a + b; }",
            solutionExplanation = "Returns a + b."
        )
        val pass = engine.evaluateChallenge("function add(a, b) { return a + b; }", challenge)
        assertTrue(pass.allPassed)
        assertEquals(2, pass.results.size)

        val fail = engine.evaluateChallenge("function add(a, b) { return a - b; }", challenge)
        assertFalse(fail.allPassed)
        assertTrue(fail.results.all { !it.passed })
    }
}
