package com.jsacademy.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jsacademy.app.domain.model.Achievement
import com.jsacademy.app.domain.model.Certificate
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.LearningHistoryItem
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.ProgressSummary
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.ReferenceEntry
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.StatMiniTile
import com.jsacademy.app.ui.components.WeeklyBarChart
import com.jsacademy.app.ui.components.iconForKey
import com.jsacademy.app.ui.theme.JSCodeFontFamily
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    learnerName: String,
    summary: ProgressSummary,
    achievementsCount: Int,
    certificatesCount: Int,
    onOpenAchievements: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = JSAcademyThemeExtras.semantic
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            JsCard(padding = 18.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = learnerName.take(2).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(learnerName, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Level ${summary.levelInfo.level} • ${summary.levelInfo.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { summary.levelInfo.progressFraction },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "${summary.totalXp} / ${summary.levelInfo.nextLevelXp} XP to next level",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMiniTile("Streak", "${summary.currentStreakDays}d", Icons.Rounded.LocalFireDepartment, semantic.streak, Modifier.weight(1f))
                StatMiniTile("Lessons", "${summary.completedLessonsCount}", Icons.Rounded.MenuBook, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                StatMiniTile("Challenges", "${summary.solvedChallengesCount}", Icons.Rounded.Code, semantic.success, Modifier.weight(1f))
            }
        }

        item {
            JsCard(padding = 6.dp) {
                ProfileRowItem("Achievements", "$achievementsCount badges unlocked", Icons.Rounded.EmojiEvents, semantic.warning, onOpenAchievements)
                ProfileRowItem("Certificates", "$certificatesCount issued", Icons.Rounded.WorkspacePremium, MaterialTheme.colorScheme.primary, onOpenCertificates)
                ProfileRowItem("Bookmarks", "${summary.bookmarksCount} saved items", Icons.Rounded.Bookmark, MaterialTheme.colorScheme.secondary, onOpenBookmarks)
                ProfileRowItem("Learning Statistics", "Weekly chart & history", Icons.Rounded.BarChart, semantic.success, onOpenStats)
                ProfileRowItem("Reference Library", "Search 87 JS entries", Icons.Rounded.Search, MaterialTheme.colorScheme.secondary, onOpenSearch)
                ProfileRowItem("JS Academy Tutor", "Offline explanations & debugger", Icons.Rounded.AutoAwesome, MaterialTheme.colorScheme.primary, onOpenAssistant)
                ProfileRowItem("Settings", "Theme, editor & goals", Icons.Rounded.Settings, MaterialTheme.colorScheme.onSurfaceVariant, onOpenSettings)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProfileRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    achievements: List<Achievement>,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val unlockedCount = achievements.count { it.unlocked }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Achievements ($unlockedCount/${achievements.size})") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(p),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(achievements, key = { it.id }) { ach ->
                JsCard(
                    borderColor = if (ach.unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else semantic.cardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (ach.unlocked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForKey(ach.iconKey),
                                null,
                                tint = if (ach.unlocked) MaterialTheme.colorScheme.onPrimaryContainer else semantic.textMuted
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "+${ach.xpBonus} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ach.unlocked) semantic.success else semantic.textMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ach.progressCurrent.toFloat() / ach.progressTarget.coerceAtLeast(1).toFloat() },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                color = if (ach.unlocked) semantic.success else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                if (ach.unlocked) "Unlocked" else "${ach.progressCurrent} / ${ach.progressTarget}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ach.unlocked) semantic.success else semantic.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificatesScreen(
    learnerName: String,
    certificates: List<Certificate>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val semantic = JSAcademyThemeExtras.semantic
    val fmt = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completion Certificates") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(p),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(certificates, key = { it.id }) { cert ->
                JsCard(
                    borderColor = if (cert.unlocked) MaterialTheme.colorScheme.secondary else semantic.cardBorder,
                    padding = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (cert.unlocked) "CERTIFICATE OF COMPLETION" else "LOCKED CERTIFICATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (cert.unlocked) MaterialTheme.colorScheme.secondary else semantic.textMuted,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            if (cert.unlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                            null,
                            tint = if (cert.unlocked) MaterialTheme.colorScheme.secondary else semantic.textMuted
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(cert.title, style = MaterialTheme.typography.headlineSmall)
                    Text(cert.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    if (cert.unlocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("Awarded to $learnerName", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "ID: ${cert.certificateCode} • ${cert.issuedAtEpochMs?.let { fmt.format(Date(it)) } ?: "Issued"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JSCodeFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val text = "I earned the JS Academy '${cert.title}' certificate!\nLearner: $learnerName\nCertificate ID: ${cert.certificateCode}"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, text)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Certificate"))
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Certificate")
                        }
                    } else {
                        LinearProgressIndicator(
                            progress = { cert.completedCount.toFloat() / cert.requiredCount.coerceAtLeast(1).toFloat() },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${cert.completedCount} / ${cert.requiredCount} modules completed (lessons + 70% quiz)",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.textMuted
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    bookmarkedIds: Set<String>,
    lessons: List<Lesson>,
    projects: List<Project>,
    challenges: List<Challenge>,
    references: List<ReferenceEntry>,
    onOpenLesson: (String) -> Unit,
    onOpenProject: (String) -> Unit,
    onOpenChallenge: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onBack: () -> Unit
) {
    val savedLessons = lessons.filter { it.id in bookmarkedIds }
    val savedProjects = projects.filter { it.id in bookmarkedIds }
    val savedChallenges = challenges.filter { it.id in bookmarkedIds }
    val savedRefs = references.filter { it.id in bookmarkedIds }
    val total = savedLessons.size + savedProjects.size + savedChallenges.size + savedRefs.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bookmarks ($total)") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        if (total == 0) {
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Bookmark, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No bookmarks yet", style = MaterialTheme.typography.titleMedium)
                    Text("Bookmark lessons, projects, or reference entries to review later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(p),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedLessons, key = { it.id }) { l ->
                    BookmarkItem(l.title, "Lesson • ${l.subtitle}", { onOpenLesson(l.id) }, { onRemoveBookmark(l.id) })
                }
                items(savedProjects, key = { it.id }) { pr ->
                    BookmarkItem(pr.title, "Project • ${pr.subtitle}", { onOpenProject(pr.id) }, { onRemoveBookmark(pr.id) })
                }
                items(savedChallenges, key = { it.id }) { c ->
                    BookmarkItem(c.title, "Challenge • ${c.difficulty.label}", { onOpenChallenge(c.id) }, { onRemoveBookmark(c.id) })
                }
                items(savedRefs, key = { it.id }) { r ->
                    BookmarkItem(r.title, "Reference • ${r.summary}", {}, { onRemoveBookmark(r.id) })
                }
            }
        }
    }
}

@Composable
private fun BookmarkItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    JsCard(onClick = onClick, padding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Bookmark, null, tint = MaterialTheme.colorScheme.secondary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.DeleteOutline, "Remove", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    summary: ProgressSummary,
    history: List<LearningHistoryItem>,
    onBack: () -> Unit
) {
    val semantic = JSAcademyThemeExtras.semantic
    val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learning Statistics") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(p),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniTile("Total XP", "${summary.totalXp}", Icons.Rounded.EmojiEvents, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    StatMiniTile("Best Streak", "${summary.longestStreakDays}d", Icons.Rounded.LocalFireDepartment, semantic.streak, Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniTile("Quizzes Passed", "${summary.passedQuizzesCount}", Icons.Rounded.Quiz, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    StatMiniTile("Projects Done", "${summary.completedProjectsCount}/${summary.totalProjectsCount}", Icons.Rounded.FolderSpecial, semantic.success, Modifier.weight(1f))
                }
            }
            item {
                JsCard {
                    Text("Last 7 Days XP", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    WeeklyBarChart(summary.weeklyStats, summary.dailyGoalXp)
                }
            }
            item {
                Text("Learning History", style = MaterialTheme.typography.titleMedium)
            }
            if (history.isEmpty()) {
                item {
                    JsCard {
                        Text("Complete a lesson, quiz, or challenge to populate your history log.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(history, key = { it.id }) { item ->
                    JsCard(padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${item.subtitle} • ${fmt.format(Date(item.timestampEpochMs))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "+${item.xpDelta} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = semantic.success,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
