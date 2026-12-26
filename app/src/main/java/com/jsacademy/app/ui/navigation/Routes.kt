package com.jsacademy.app.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Route(val pattern: String) {
    data object Onboarding : Route("onboarding")
    data object Home : Route("home")
    data object Learn : Route("learn")
    data object Practice : Route("practice")
    data object Projects : Route("projects")
    data object Profile : Route("profile")

    data object ModuleDetail : Route("module/{moduleId}") {
        fun create(moduleId: String) = "module/${Uri.encode(moduleId)}"
    }

    data object LessonViewer : Route("lesson/{lessonId}") {
        fun create(lessonId: String) = "lesson/${Uri.encode(lessonId)}"
    }

    data object Quiz : Route("quiz/{moduleId}") {
        fun create(moduleId: String) = "quiz/${Uri.encode(moduleId)}"
    }

    data object ChallengeDetail : Route("challenge/{challengeId}?daily={daily}") {
        fun create(challengeId: String, isDaily: Boolean = false) =
            "challenge/${Uri.encode(challengeId)}?daily=$isDaily"
    }

    data object ProjectDetail : Route("project/{projectId}") {
        fun create(projectId: String) = "project/${Uri.encode(projectId)}"
    }

    data object Playground : Route("playground?code={code}") {
        fun create(initialCode: String = "") =
            if (initialCode.isBlank()) "playground?code="
            else "playground?code=${Uri.encode(initialCode)}"
    }

    data object Achievements : Route("achievements")
    data object Bookmarks : Route("bookmarks")
    data object Search : Route("search")
    data object Stats : Route("stats")
    data object Certificates : Route("certificates")
    data object Settings : Route("settings")

    data object Assistant : Route("assistant?error={error}&code={code}") {
        fun create(error: String = "", code: String = "") =
            "assistant?error=${Uri.encode(error)}&code=${Uri.encode(code)}"
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(Route.Home.pattern, "Home", Icons.Rounded.Home),
    LEARN(Route.Learn.pattern, "Learn", Icons.Rounded.MenuBook),
    PRACTICE(Route.Practice.pattern, "Practice", Icons.Rounded.Code),
    PROJECTS(Route.Projects.pattern, "Projects", Icons.Rounded.FolderSpecial),
    PROFILE(Route.Profile.pattern, "Profile", Icons.Rounded.Person)
}
