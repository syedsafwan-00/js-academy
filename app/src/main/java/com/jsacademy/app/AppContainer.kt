package com.jsacademy.app

import android.content.Context
import com.jsacademy.app.data.local.db.JSAcademyDatabase
import com.jsacademy.app.data.local.preferences.UserPreferencesDataStore
import com.jsacademy.app.data.repository.CurriculumRepositoryImpl
import com.jsacademy.app.data.repository.ProgressRepositoryImpl
import com.jsacademy.app.domain.repository.AssistantService
import com.jsacademy.app.domain.repository.CodeExecutionEngine
import com.jsacademy.app.domain.repository.CurriculumRepository
import com.jsacademy.app.domain.repository.PreferencesRepository
import com.jsacademy.app.domain.repository.ProgressRepository
import com.jsacademy.app.engine.LocalLearningAssistant
import com.jsacademy.app.engine.QuickJsExecutionEngine
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val database: JSAcademyDatabase = JSAcademyDatabase.create(context)
    val preferencesRepository: PreferencesRepository = UserPreferencesDataStore(context)

    val curriculumRepository: CurriculumRepository = CurriculumRepositoryImpl(
        context = context,
        dao = database.curriculumDao(),
        preferencesRepository = preferencesRepository,
        json = json
    )

    val progressRepository: ProgressRepository = ProgressRepositoryImpl(
        progressDao = database.progressDao(),
        curriculumRepository = curriculumRepository,
        preferencesRepository = preferencesRepository,
        json = json
    )

    val codeExecutionEngine: CodeExecutionEngine = QuickJsExecutionEngine(json = json)

    val assistantService: AssistantService = LocalLearningAssistant(
        curriculumRepository = curriculumRepository,
        progressRepository = progressRepository,
        json = json
    )
}
