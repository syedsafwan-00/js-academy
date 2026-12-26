package com.jsacademy.app

import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.CurriculumBundle
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.ReferenceEntry
import com.jsacademy.app.engine.QuickJsExecutionEngine
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CurriculumVerificationTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val engine = QuickJsExecutionEngine(json)
    private val assetsDir = File("src/main/assets/curriculum")

    private fun loadAllModules() = listOf(
        "level1_m1_m4.json",
        "level1_m5_m8.json",
        "level2_m9_m14.json",
        "level3_m15_m19.json",
        "level4_m20_m22.json"
    ).flatMap { fileName ->
        val raw = File(assetsDir, fileName).readText()
        json.decodeFromString<CurriculumBundle>(raw).modules
    }

    @Test
    fun verifiesAllCurriculumCountsAndSchema() {
        val modules = loadAllModules()
        val challenges = json.decodeFromString<List<Challenge>>(File(assetsDir, "challenges.json").readText())
        val projects = json.decodeFromString<List<Project>>(File(assetsDir, "projects.json").readText())
        val refs = json.decodeFromString<List<ReferenceEntry>>(File(assetsDir, "reference.json").readText())

        assertEquals(22, modules.size)
        assertTrue("Expected 50+ lessons, got ${modules.sumOf { it.lessons.size }}", modules.sumOf { it.lessons.size } >= 50)
        assertTrue("Expected 130+ quiz Qs", modules.sumOf { it.moduleQuiz.size } >= 130)
        assertEquals(30, challenges.size)
        assertEquals(15, projects.size)
        assertTrue("Expected 80+ refs, got ${refs.size}", refs.size >= 80)

        // Ensure unique IDs across everything
        assertEquals(modules.size, modules.map { it.id }.toSet().size)
        val allLessons = modules.flatMap { it.lessons }
        assertEquals(allLessons.size, allLessons.map { it.id }.toSet().size)
        assertEquals(challenges.size, challenges.map { it.id }.toSet().size)
        assertEquals(projects.size, projects.map { it.id }.toSet().size)
        assertEquals(refs.size, refs.map { it.id }.toSet().size)
    }

    @Test
    fun verifiesAllChallengeSolutionsPassQuickJsTests() = runBlocking {
        val challenges = json.decodeFromString<List<Challenge>>(File(assetsDir, "challenges.json").readText())
        val failures = mutableListOf<String>()

        for (ch in challenges) {
            if (ch.options.isNotEmpty() && ch.testCases.isEmpty()) {
                if (ch.correctOption !in ch.options) {
                    failures.add("${ch.id}: correctOption not in options")
                }
                continue
            }
            val result = engine.evaluateChallenge(ch.solutionCode, ch, timeoutMs = 2000L)
            if (!result.allPassed) {
                val detail = result.results.filterNot { it.passed }
                    .joinToString("; ") { "${it.description}: expected='${it.expected}' actual='${it.actual}' err='${it.errorMessage}'" }
                failures.add("${ch.id} (${ch.title}) FAILED -> $detail")
            }
        }
        assertTrue("Challenge verification failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun verifiesAllRunnableLessonExamplesAndSolutionsExecuteCleanly() = runBlocking {
        val modules = loadAllModules()
        val failures = mutableListOf<String>()

        for (mod in modules) {
            for (lesson in mod.lessons) {
                val ex = lesson.codeExample
                if (ex.runnableInSandbox && !ex.code.contains("export ")) {
                    val res = engine.execute(ex.code, timeoutMs = 2000L)
                    if (!res.success) {
                        failures.add("Lesson ${lesson.id} example failed: ${res.errorMessage}")
                    } else if (ex.expectedOutput.isNotBlank()) {
                        val actual = res.consoleEntries.joinToString("\n") { it.text }.trim()
                        val expected = ex.expectedOutput.trim()
                        if (actual != expected) {
                            failures.add("Lesson ${lesson.id} output mismatch:\n  expected: ${expected.replace("\n", "\\n")}\n  actual:   ${actual.replace("\n", "\\n")}")
                        }
                    }
                }
                val taskSol = lesson.practiceTask.solutionCode
                if (lesson.practiceTask.runnableInSandbox && taskSol.isNotBlank()) {
                    val res = engine.execute(taskSol, timeoutMs = 2000L)
                    if (!res.success) {
                        failures.add("Lesson ${lesson.id} practice solution failed: ${res.errorMessage}")
                    } else if (lesson.practiceTask.expectedOutput.isNotBlank()) {
                        val actual = res.consoleEntries.joinToString("\n") { it.text }.trim()
                        val expected = lesson.practiceTask.expectedOutput.trim()
                        if (actual != expected) {
                            failures.add("Lesson ${lesson.id} task output mismatch:\n  expected: ${expected.replace("\n", "\\n")}\n  actual:   ${actual.replace("\n", "\\n")}")
                        }
                    }
                }
            }
        }
        assertTrue("Lesson verification failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }
}
