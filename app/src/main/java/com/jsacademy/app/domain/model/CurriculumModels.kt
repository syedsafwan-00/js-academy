package com.jsacademy.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    PROFESSIONAL("Professional")
}

@Serializable
enum class RuntimeEnv(val label: String) {
    UNIVERSAL("JS (QuickJS / Browser / Node)"),
    BROWSER("Browser DOM"),
    NODE("Node.js"),
    HTML_WEB("HTML + CSS + JS")
}

@Serializable
enum class QuestionType(val label: String) {
    MULTIPLE_CHOICE("Multiple Choice"),
    TRUE_FALSE("True / False"),
    PREDICT_OUTPUT("Predict Output"),
    FIND_ERROR("Find the Error"),
    ARRANGE_CODE("Arrange Code"),
    FILL_BLANK("Fill the Blank")
}

@Serializable
enum class ChallengeCategory(val label: String) {
    OUTPUT_PREDICTION("Output Prediction"),
    FIND_ERROR("Find the Error"),
    COMPLETE_CODE("Complete Code"),
    WRITE_CODE("Write Code"),
    LOGIC("Logic Building"),
    REAL_WORLD("Real-World")
}

@Serializable
enum class ReferenceCategory(val label: String) {
    KEYWORDS("Keywords"),
    OPERATORS("Operators"),
    ARRAY_METHODS("Array Methods"),
    STRING_METHODS("String Methods"),
    OBJECT_METHODS("Object Methods"),
    DOM_METHODS("DOM Methods"),
    BUILT_INS("Built-in Functions"),
    ERRORS("Common Errors"),
    ASYNC_ES6("Async & ES6+"),
    NODE_JS("Node.js Basics")
}

@Serializable
data class CurriculumLevel(
    val number: Int,
    val title: String,
    val subtitle: String,
    val description: String
)

@Serializable
data class CodeExample(
    val title: String,
    val code: String,
    val expectedOutput: String,
    val lineExplanations: List<LineExplanation> = emptyList(),
    val runnableInSandbox: Boolean = true,
    val runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL
)

@Serializable
data class LineExplanation(
    val line: String,
    val explanation: String
)

@Serializable
data class PracticeTask(
    val prompt: String,
    val starterCode: String,
    val hint: String,
    val expectedOutput: String = "",
    val validationExpression: String = "",
    val solutionCode: String = "",
    val runnableInSandbox: Boolean = true
)

@Serializable
data class Lesson(
    val id: String,
    val moduleId: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL,
    val introduction: String,
    val simpleExplanation: String,
    val detailedExplanation: String,
    val syntax: String,
    val codeExample: CodeExample,
    val extraExamples: List<CodeExample> = emptyList(),
    val practicalApplications: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val importantNotes: List<String> = emptyList(),
    val terminology: Map<String, String> = emptyMap(),
    val practiceTask: PracticeTask,
    val miniQuiz: QuizQuestion? = null,
    val xpReward: Int = 50
)

@Serializable
data class QuizQuestion(
    val id: String,
    val moduleId: String,
    val type: QuestionType,
    val prompt: String,
    val codeSnippet: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val arrangeLines: List<String> = emptyList(),
    val explanation: String
)

@Serializable
data class CurriculumModule(
    val id: String,
    val number: Int,
    val level: Int,
    val title: String,
    val subtitle: String,
    val introduction: String,
    val iconKey: String,
    val estimatedMinutes: Int,
    val runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL,
    val topicsCovered: List<String> = emptyList(),
    val keyTakeaways: List<String> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    val moduleQuiz: List<QuizQuestion> = emptyList()
)

@Serializable
data class TestCase(
    val id: String,
    val description: String,
    val inputDisplay: String = "",
    val testScript: String = "",
    val expectedOutput: String,
    val isStdoutMatch: Boolean = false
)

@Serializable
data class Challenge(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val category: ChallengeCategory,
    val moduleId: String = "",
    val xpReward: Int,
    val problemStatement: String,
    val exampleInput: String,
    val expectedOutput: String,
    val starterCode: String,
    val hints: List<String>,
    val testCases: List<TestCase>,
    val solutionCode: String,
    val solutionExplanation: String,
    val options: List<String> = emptyList(),
    val correctOption: String = ""
)

@Serializable
data class ProjectTask(
    val id: String,
    val title: String,
    val description: String,
    val stepByStep: String
)

@Serializable
data class Project(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val subtitle: String,
    val overview: String,
    val skillsRequired: List<String>,
    val instructions: List<String>,
    val starterCode: String,
    val htmlPreviewCode: String = "",
    val runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL,
    val tasks: List<ProjectTask>,
    val expectedResult: String,
    val xpReward: Int
)

@Serializable
data class ReferenceEntry(
    val id: String,
    val title: String,
    val category: ReferenceCategory,
    val syntax: String,
    val summary: String,
    val example: String,
    val output: String = "",
    val runtimeEnv: RuntimeEnv = RuntimeEnv.UNIVERSAL,
    val notes: String = "",
    val relatedModuleId: String = ""
)

@Serializable
data class CurriculumBundle(
    val version: Int = 1,
    val modules: List<CurriculumModule> = emptyList()
)
