package com.jsacademy.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jsacademy.app.domain.model.Achievement
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.ProgressSummary
import com.jsacademy.app.ui.components.DifficultyBadge
import com.jsacademy.app.ui.components.JsCard
import com.jsacademy.app.ui.components.JsProgressRing
import com.jsacademy.app.ui.components.SectionHeader
import com.jsacademy.app.ui.components.StreakPill
import com.jsacademy.app.ui.components.WeeklyBarChart
import com.jsacademy.app.ui.components.iconForKey
import com.jsacademy.app.ui.theme.JSAcademyThemeExtras

@Composable
fun HomeScreen(
    learnerName: String,
    summary: ProgressSummary,
    nextLesson: Lesson?,
    recentlyCompleted: List<Lesson>,
    dailyChallenge: Challenge?,
    achievements: List<Achievement>,
    onContinueLearning: (String) -> Unit,
    onOpenDailyChallenge: (String) -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = JSAcademyThemeExtras.semantic
    val unlockedBadges = achievements.filter { it.unlocked }.ifEmpty { achievements.take(4) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Greeting + Streak + Search
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back, $learnerName",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Level ${summary.levelInfo.level} • ${summary.levelInfo.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StreakPill(summary.currentStreakDays)
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Course Progress + Daily Goal Hero Card
        item {
            JsCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                padding = 18.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    JsProgressRing(
                        progress = summary.overallCompletionPercent / 100f,
                        size = 80.dp,
                        strokeWidth = 8.dp,
                        centerLabel = "${summary.overallCompletionPercent}%"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Course Mastery",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${summary.completedLessonsCount}/${summary.totalLessonsCount} lessons • ${summary.completedModulesCount}/${summary.totalModulesCount} modules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Daily goal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${summary.todayXp} / ${summary.dailyGoalXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (summary.todayXp >= summary.dailyGoalXp) semantic.success else MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { summary.dailyGoalFraction },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            color = if (summary.todayXp >= summary.dailyGoalXp) semantic.success else MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
                if (nextLesson != null) {
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onContinueLearning(nextLesson.id) },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Continue Learning",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Quick Tools Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionChip(
                    label = "Playground",
                    icon = Icons.Rounded.Terminal,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenPlayground,
                    modifier = Modifier.weight(1f)
                )
                QuickActionChip(
                    label = "Reference",
                    icon = Icons.Rounded.MenuBook,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onOpenSearch,
                    modifier = Modifier.weight(1f)
                )
                QuickActionChip(
                    label = "JS Tutor",
                    icon = Icons.Rounded.AutoAwesome,
                    tint = semantic.success,
                    onClick = onOpenAssistant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recommended Next Lesson
        if (nextLesson != null) {
            item {
                SectionHeader("Recommended Next Lesson")
                Spacer(Modifier.height(8.dp))
                JsCard(onClick = { onContinueLearning(nextLesson.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MODULE ${nextLesson.moduleId.removePrefix("m")} • ${nextLesson.estimatedMinutes} MIN • +${nextLesson.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(nextLesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                nextLesson.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Daily Coding Challenge
        if (dailyChallenge != null) {
            item {
                SectionHeader("Daily Coding Challenge")
                Spacer(Modifier.height(8.dp))
                JsCard(
                    onClick = { onOpenDailyChallenge(dailyChallenge.id) },
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.32f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DifficultyBadge(dailyChallenge.difficulty)
                            if (summary.dailyChallengeCompletedToday) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = semantic.success, modifier = Modifier.size(14.dp))
                                    Text("Done Today", style = MaterialTheme.typography.labelSmall, color = semantic.success)
                                }
                            } else {
                                Text(
                                    "+${dailyChallenge.xpReward + 50} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.warning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Icon(Icons.Rounded.Code, null, tint = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(dailyChallenge.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        dailyChallenge.problemStatement,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Weekly Statistics
        item {
            SectionHeader("Weekly Learning Activity", actionLabel = "Details", onAction = onOpenStats)
            Spacer(Modifier.height(8.dp))
            JsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${summary.weeklyStats.sumOf { it.xpEarned }} XP last 7 days",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${summary.totalXp} total XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(12.dp))
                WeeklyBarChart(stats = summary.weeklyStats, dailyGoalXp = summary.dailyGoalXp)
            }
        }

        // Recently Completed Lessons
        if (recentlyCompleted.isNotEmpty()) {
            item {
                SectionHeader("Recently Completed")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentlyCompleted.take(3).forEach { lesson ->
                        JsCard(onClick = { onContinueLearning(lesson.id) }, padding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = semantic.success, modifier = Modifier.size(20.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(lesson.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Achievement Badges Preview
        item {
            SectionHeader("Achievement Badges", actionLabel = "See All", onAction = onOpenAchievements)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(unlockedBadges) { badge ->
                    JsCard(
                        modifier = Modifier.width(134.dp),
                        onClick = onOpenAchievements,
                        padding = 12.dp,
                        borderColor = if (badge.unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else semantic.cardBorder
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (badge.unlocked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForKey(badge.iconKey),
                                contentDescription = null,
                                tint = if (badge.unlocked) MaterialTheme.colorScheme.onPrimaryContainer else semantic.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(badge.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (badge.unlocked) "Unlocked" else "${badge.progressCurrent}/${badge.progressTarget}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (badge.unlocked) semantic.success else semantic.textMuted
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
