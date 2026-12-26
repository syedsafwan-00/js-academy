package com.jsacademy.app.data.repository

import android.content.Context
import com.jsacademy.app.data.local.db.ChallengeEntity
import com.jsacademy.app.data.local.db.CurriculumDao
import com.jsacademy.app.data.local.db.LessonEntity
import com.jsacademy.app.data.local.db.ModuleEntity
import com.jsacademy.app.data.local.db.ProjectEntity
import com.jsacademy.app.data.local.db.QuizQuestionEntity
import com.jsacademy.app.data.local.db.ReferenceEntity
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.CurriculumBundle
import com.jsacademy.app.domain.model.CurriculumLevel
import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.QuizQuestion
import com.jsacademy.app.domain.model.ReferenceEntry
import com.jsacademy.app.domain.model.RuntimeEnv
import com.jsacademy.app.domain.repository.CurriculumRepository
import com.jsacademy.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class CurriculumRepositoryImpl(
    private val context: Context,
    private val dao: CurriculumDao,
    private val preferencesRepository: PreferencesRepository,
    private val json: Json
) : CurriculumRepository {

    companion object {
        const val CURRENT_CONTENT_VERSION = 1

        val CURRICULUM_LEVELS = listOf(
            CurriculumLevel(
                number = 1,
                title = "JavaScript Fundamentals",
                subtitle = "Modules 1–8",
                description = "Build rock-solid foundations: syntax, variables, operators, control flow, loops, functions, arrays, and strings."
            ),
            CurriculumLevel(
                number = 2,
                title = "Intermediate JavaScript",
                subtitle = "Modules 9–14",
                description = "Master objects, closures, execution context, DOM manipulation, events, async/await, and error handling."
            ),
            CurriculumLevel(
                number = 3,
                title = "Advanced JavaScript",
                subtitle = "Modules 15–19",
                description = "Level up with ES6+, OOP and prototypes, ES modules, Web APIs, generators, symbols, Proxy, and memory."
            ),
            CurriculumLevel(
                number = 4,
                title = "Professional Development",
                subtitle = "Modules 20–22",
                description = "Ship real apps combining HTML/CSS/JS, Node.js and Express fundamentals, Git, debugging, and testing."
            )
        )

        private val MODULE_ASSET_FILES = listOf(
            "curriculum/level1_m1_m4.json",
            "curriculum/level1_m5_m8.json",
            "curriculum/level2_m9_m14.json",
            "curriculum/level3_m15_m19.json",
            "curriculum/level4_m20_m22.json"
        )
    }

    private val seedMutex = Mutex()

    override suspend fun ensureSeeded() {
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                val seededVersion = preferencesRepository.preferences.first().seededContentVersion
                val moduleCount = dao.countModules()
                if (seededVersion >= CURRENT_CONTENT_VERSION && moduleCount >= 22) {
                    return@withContext
                }

                val allModules = mutableListOf<CurriculumModule>()
                for (assetPath in MODULE_ASSET_FILES) {
                    val raw = context.assets.open(assetPath).bufferedReader().use { it.readText() }
                    val bundle = json.decodeFromString<CurriculumBundle>(raw)
                    allModules.addAll(bundle.modules)
                }

                val moduleEntities = allModules.map { mod ->
                    ModuleEntity(
                        id = mod.id,
                        number = mod.number,
                        level = mod.level,
                        title = mod.title,
                        subtitle = mod.subtitle,
                        introduction = mod.introduction,
                        iconKey = mod.iconKey,
                        estimatedMinutes = mod.estimatedMinutes,
                        runtimeEnv = mod.runtimeEnv.name,
                        topicsCoveredJson = json.encodeToString(mod.topicsCovered),
                        keyTakeawaysJson = json.encodeToString(mod.keyTakeaways)
                    )
                }

                val lessonEntities = allModules.flatMap { mod ->
                    mod.lessons.map { lesson ->
                        LessonEntity(
                            id = lesson.id,
                            moduleId = mod.id,
                            orderIndex = lesson.orderIndex,
                            title = lesson.title,
                            subtitle = lesson.subtitle,
                            estimatedMinutes = lesson.estimatedMinutes,
                            runtimeEnv = lesson.runtimeEnv.name,
                            lessonJson = json.encodeToString(lesson)
                        )
                    }
                }

                val quizEntities = allModules.flatMap { mod ->
                    mod.moduleQuiz.map { q ->
                        QuizQuestionEntity(
                            id = q.id,
                            moduleId = mod.id,
                            questionJson = json.encodeToString(q)
                        )
                    }
                }

                val challengesRaw = context.assets.open("curriculum/challenges.json")
                    .bufferedReader().use { it.readText() }
                val challenges = json.decodeFromString<List<Challenge>>(challengesRaw)
                val challengeEntities = challenges.mapIndexed { index, ch ->
                    ChallengeEntity(
                        id = ch.id,
                        orderIndex = index,
                        difficulty = ch.difficulty.name,
                        category = ch.category.name,
                        moduleId = ch.moduleId,
                        title = ch.title,
                        challengeJson = json.encodeToString(ch)
                    )
                }

                val projectsRaw = context.assets.open("curriculum/projects.json")
                    .bufferedReader().use { it.readText() }
                val projects = json.decodeFromString<List<Project>>(projectsRaw)
                val projectEntities = projects.mapIndexed { index, project ->
                    ProjectEntity(
                        id = project.id,
                        orderIndex = index,
                        difficulty = project.difficulty.name,
                        title = project.title,
                        projectJson = json.encodeToString(project)
                    )
                }

                val referenceRaw = context.assets.open("curriculum/reference.json")
                    .bufferedReader().use { it.readText() }
                val refs = json.decodeFromString<List<ReferenceEntry>>(referenceRaw)
                val refEntities = refs.map { ref ->
                    ReferenceEntity(
                        id = ref.id,
                        category = ref.category.name,
                        title = ref.title,
                        entryJson = json.encodeToString(ref)
                    )
                }

                dao.insertModules(moduleEntities)
                dao.insertLessons(lessonEntities)
                dao.insertQuizQuestions(quizEntities)
                dao.insertChallenges(challengeEntities)
                dao.insertProjects(projectEntities)
                dao.insertReferenceEntries(refEntities)
                preferencesRepository.setSeededContentVersion(CURRENT_CONTENT_VERSION)
            }
        }
    }

    override fun observeLevels(): Flow<List<CurriculumLevel>> = flowOf(CURRICULUM_LEVELS)

    override fun observeModules(): Flow<List<CurriculumModule>> = combine(
        dao.observeModules(),
        dao.observeAllLessons()
    ) { modules, lessons ->
        val lessonsByModule = lessons.groupBy { it.moduleId }
        modules.map { mod ->
            mod.toDomain(
                lessons = lessonsByModule[mod.id]
                    ?.sortedBy { it.orderIndex }
                    ?.map { json.decodeFromString<Lesson>(it.lessonJson) }
                    .orEmpty(),
                quiz = emptyList()
            )
        }
    }

    override fun observeModule(moduleId: String): Flow<CurriculumModule?> = combine(
        dao.observeModule(moduleId),
        dao.observeLessonsForModule(moduleId),
        dao.observeQuizForModule(moduleId)
    ) { mod, lessons, quizzes ->
        mod?.toDomain(
            lessons = lessons.map { json.decodeFromString<Lesson>(it.lessonJson) },
            quiz = quizzes.map { json.decodeFromString<QuizQuestion>(it.questionJson) }
        )
    }

    override fun observeLessonsForModule(moduleId: String): Flow<List<Lesson>> =
        dao.observeLessonsForModule(moduleId).map { list ->
            list.map { json.decodeFromString<Lesson>(it.lessonJson) }
        }

    override fun observeLesson(lessonId: String): Flow<Lesson?> =
        dao.observeLesson(lessonId).map { entity ->
            entity?.let { json.decodeFromString<Lesson>(it.lessonJson) }
        }

    override fun observeAllLessons(): Flow<List<Lesson>> =
        dao.observeAllLessons().map { list ->
            list.map { json.decodeFromString<Lesson>(it.lessonJson) }
        }

    override fun observeQuizForModule(moduleId: String): Flow<List<QuizQuestion>> =
        dao.observeQuizForModule(moduleId).map { list ->
            list.map { json.decodeFromString<QuizQuestion>(it.questionJson) }
        }

    override fun observeChallenges(): Flow<List<Challenge>> =
        dao.observeChallenges().map { list ->
            list.map { json.decodeFromString<Challenge>(it.challengeJson) }
        }

    override fun observeChallenge(challengeId: String): Flow<Challenge?> =
        dao.observeChallenge(challengeId).map { entity ->
            entity?.let { json.decodeFromString<Challenge>(it.challengeJson) }
        }

    override fun observeProjects(): Flow<List<Project>> =
        dao.observeProjects().map { list ->
            list.map { json.decodeFromString<Project>(it.projectJson) }
        }

    override fun observeProject(projectId: String): Flow<Project?> =
        dao.observeProject(projectId).map { entity ->
            entity?.let { json.decodeFromString<Project>(it.projectJson) }
        }

    override fun observeReferenceEntries(): Flow<List<ReferenceEntry>> =
        dao.observeReferenceEntries().map { list ->
            list.map { json.decodeFromString<ReferenceEntry>(it.entryJson) }
        }

    override suspend fun getAllModules(): List<CurriculumModule> = withContext(Dispatchers.IO) {
        val lessonsByModule = dao.getAllLessons().groupBy { it.moduleId }
        val quizByModule = dao.getAllQuizQuestions().groupBy { it.moduleId }
        dao.getAllModules().map { mod ->
            mod.toDomain(
                lessons = lessonsByModule[mod.id]
                    ?.sortedBy { it.orderIndex }
                    ?.map { json.decodeFromString<Lesson>(it.lessonJson) }
                    .orEmpty(),
                quiz = quizByModule[mod.id]
                    ?.map { json.decodeFromString<QuizQuestion>(it.questionJson) }
                    .orEmpty()
            )
        }
    }

    override suspend fun getAllLessons(): List<Lesson> = withContext(Dispatchers.IO) {
        dao.getAllLessons().map { json.decodeFromString<Lesson>(it.lessonJson) }
    }

    override suspend fun getAllChallenges(): List<Challenge> = withContext(Dispatchers.IO) {
        dao.getAllChallenges().map { json.decodeFromString<Challenge>(it.challengeJson) }
    }

    override suspend fun getAllProjects(): List<Project> = withContext(Dispatchers.IO) {
        dao.getAllProjects().map { json.decodeFromString<Project>(it.projectJson) }
    }

    override suspend fun getAllReferenceEntries(): List<ReferenceEntry> = withContext(Dispatchers.IO) {
        dao.getAllReferenceEntries().map { json.decodeFromString<ReferenceEntry>(it.entryJson) }
    }

    private fun ModuleEntity.toDomain(
        lessons: List<Lesson>,
        quiz: List<QuizQuestion>
    ): CurriculumModule = CurriculumModule(
        id = id,
        number = number,
        level = level,
        title = title,
        subtitle = subtitle,
        introduction = introduction,
        iconKey = iconKey,
        estimatedMinutes = estimatedMinutes,
        runtimeEnv = runCatching { RuntimeEnv.valueOf(runtimeEnv) }.getOrDefault(RuntimeEnv.UNIVERSAL),
        topicsCovered = runCatching { json.decodeFromString<List<String>>(topicsCoveredJson) }.getOrDefault(emptyList()),
        keyTakeaways = runCatching { json.decodeFromString<List<String>>(keyTakeawaysJson) }.getOrDefault(emptyList()),
        lessons = lessons,
        moduleQuiz = quiz
    )
}
