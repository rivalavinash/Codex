package com.lifeos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

data class TaskItem(
    val title: String,
    val category: String,
    val deadline: String,
    val priority: String,
    val reminderType: String
)

data class HabitItem(
    val name: String,
    val streak: Int,
    val reminderType: String,
    val successRate: String
)

data class JournalEntry(
    val date: String,
    val gratitude: String,
    val winsLosses: String,
    val moodEnergy: String,
    val media: String
)

enum class AppSection(val label: String, val icon: ImageVector) {
    Tasks("Task Hub", Icons.Default.List),
    DailyPlanner("Daily Plan", Icons.Default.Timer),
    WeeklyPlanning("Weekly Plan", Icons.Default.DateRange),
    MonthlyReview("Monthly Review", Icons.Default.Flag),
    WeeklyReview("Weekly Review", Icons.Default.CheckCircle),
    Habits("Habit Tracker", Icons.Default.EventRepeat),
    Journal("Daily Journal", Icons.Default.Home),
    Insights("Insights", Icons.Default.Psychology)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LifeOSApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeOSApp() {
    var selected by remember { mutableStateOf(AppSection.Tasks) }
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        topBar = { TopAppBar(title = { Text("LifeOS: Focus + Goals") }) },
        bottomBar = {
            if (!isTablet) {
                NavigationBar {
                    AppSection.entries.take(5).forEach { section ->
                        NavigationBarItem(
                            selected = section == selected,
                            onClick = { selected = section },
                            icon = { Icon(section.icon, contentDescription = section.label) },
                            label = { Text(section.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            if (isTablet) {
                NavigationRail {
                    AppSection.entries.forEach { section ->
                        NavigationRailItem(
                            selected = selected == section,
                            onClick = { selected = section },
                            icon = { Icon(section.icon, contentDescription = section.label) },
                            label = { Text(section.label) }
                        )
                    }
                }
            }
            SectionContent(selected)
        }
    }
}

@Composable
fun SectionContent(section: AppSection) {
    val tasks = listOf(
        TaskItem("Prepare sprint board", "Work", "Today 6 PM", "High", "One-time"),
        TaskItem("Buy gym shoes", "Personal", "Tomorrow", "Medium", "Interval"),
        TaskItem("Plan backlog grooming", "Inbox", "Friday", "High", "Auto")
    )

    val habits = listOf(
        HabitItem("Morning meditation", 8, "Interval 2h", "92%"),
        HabitItem("Water intake", 14, "One tap logging", "88%")
    )

    val journal = listOf(
        JournalEntry("Mon", "Family + health", "Won: deep work / Loss: late start", "🙂 High", "Photo of sunrise"),
        JournalEntry("Tue", "Learning", "Won: workout / Loss: sugar snack", "😐 Medium", "Voice note")
    )

    when (section) {
        AppSection.Tasks -> TaskHub(tasks)
        AppSection.DailyPlanner -> DailyPlanner(tasks)
        AppSection.WeeklyPlanning -> WeeklyPlanning()
        AppSection.MonthlyReview -> MonthlyReview()
        AppSection.WeeklyReview -> WeeklyReview(habits)
        AppSection.Habits -> HabitTracker(habits)
        AppSection.Journal -> DailyJournal(journal)
        AppSection.Insights -> Insights()
    }
}

@Composable
fun TaskHub(tasks: List<TaskItem>) = SectionColumn("Task Management") {
    InfoCard("Modules", "Todo list, categories, deadlines, priority matrix, reminders, backlog/inbox")
    items(tasks) {
        InfoCard(it.title, "${it.category} • ${it.deadline} • ${it.priority} • Reminder: ${it.reminderType}")
    }
}

@Composable
fun DailyPlanner(tasks: List<TaskItem>) = SectionColumn("Daily Planner") {
    InfoCard("Workflow", "Task import, time blocking, focus tasks, energy level planning, brain dump")
    items(tasks.take(2)) {
        InfoCard("Focus Block: ${it.title}", "Energy sync + timer + one tap completion")
    }
}

@Composable
fun WeeklyPlanning() = SectionColumn("Weekly Planning") {
    items(
        listOf(
            "Calendar sync + capacity check",
            "Goal alignment + weekly priorities",
            "Deadline balancing across work/personal"
        )
    ) { InfoCard("Week Plan", it) }
}

@Composable
fun MonthlyReview() = SectionColumn("Monthly Review") {
    items(
        listOf(
            "Progress tracking dashboard",
            "Long-term goals status",
            "Mood trend chart (energy vs mood)",
            "Goal progress by category"
        )
    ) { InfoCard("Review", it) }
}

@Composable
fun WeeklyReview(habits: List<HabitItem>) = SectionColumn("Weekly Review") {
    InfoCard("Metrics", "Habit heatmap, success rate score, wins/losses, correction window, achievements, improvement areas")
    items(habits) {
        InfoCard(it.name, "Streak ${it.streak} days • Success ${it.successRate}")
    }
}

@Composable
fun HabitTracker(habits: List<HabitItem>) = SectionColumn("Habit Tracker") {
    InfoCard("Reminder Engine", "One-time, interval, one-tap logging, auto-update, visual confirmation")
    InfoCard("Sync", "Note sync with goals, journal integration, success streak timeline")
    items(habits) {
        InfoCard(it.name, "Streak ${it.streak} • Reminder ${it.reminderType}")
    }
}

@Composable
fun DailyJournal(entries: List<JournalEntry>) = SectionColumn("Daily Journal") {
    InfoCard("Prompts", "Gratitude, wins/losses, lessons, brain dump, mood icon, energy level")
    InfoCard("Automation", "Auto summary from habit stats + task success + media + night review + tomorrow readiness")
    items(entries) {
        InfoCard(it.date, "${it.gratitude} • ${it.winsLosses} • ${it.moodEnergy} • ${it.media}")
    }
}

@Composable
fun Insights() = SectionColumn("Insights") {
    items(
        listOf(
            "Priority matrix coverage",
            "Task completion trend",
            "Mood-energy correlation",
            "Habit consistency score"
        )
    ) { InfoCard("Smart Insight", it) }
}

@Composable
fun SectionColumn(title: String, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text(title, style = MaterialTheme.typography.headlineSmall) }
        content()
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
