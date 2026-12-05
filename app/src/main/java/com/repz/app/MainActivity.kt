package com.repz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF0B0D12)
private val Surface = Color(0xFF171B24)
private val Lime = Color(0xFFC6FF4D)
private val Muted = Color(0xFF9299A8)
private val White = Color(0xFFF5F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RepzApp() }
    }
}

@Composable
private fun RepzApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            background = Background,
            surface = Surface,
            onPrimary = Background,
            onBackground = White,
            onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = Surface, contentColor = White) {
                    val items = listOf(
                        Triple("Home", Icons.Default.Home, 0),
                        Triple("Plan", Icons.Default.FitnessCenter, 1),
                        Triple("Library", Icons.Default.GridView, 2),
                        Triple("Progress", Icons.Default.Insights, 3),
                        Triple("Profile", Icons.Default.Person, 4)
                    )
                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lime,
                                selectedTextColor = Lime,
                                indicatorColor = Color(0xFF303A25),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (selectedTab) {
                    0 -> HomeScreen(onStartPlan = { selectedTab = 1 })
                    1 -> PlanScreen()
                    2 -> LibraryScreen()
                    3 -> ProgressScreen()
                    else -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Background).padding(horizontal = 20.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(onStartPlan: () -> Unit) {
    PageColumn {
        Spacer(Modifier.height(24.dp))
        Text("REPZ", color = Lime, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        Spacer(Modifier.height(22.dp))
        Text("BUILD YOUR\nNEXT REP.", color = White, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("A training plan that adapts to your life.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR NEXT SESSION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFF303A25), shape = CircleShape) {
                        Text("READY", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Start with a plan", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Set your experience, goals, equipment and schedule. REPZ will shape a sensible routine around them.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onStartPlan,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Background),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("BUILD MY PLAN", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("YOUR TRAINING SPACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("0", "Workouts", Modifier.weight(1f))
            StatCard("—", "Streak", Modifier.weight(1f))
            StatCard("0 min", "Active", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Small steps. Consistent reps. Long-term progress.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(label, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PlanScreen() {
    var experience by remember { mutableStateOf("Beginner") }
    var location by remember { mutableStateOf("Home") }
    var days by remember { mutableIntStateOf(3) }
    var goal by remember { mutableStateOf("Build strength") }
    PageColumn {
        Spacer(Modifier.height(24.dp))
        Text("YOUR PLAN", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Text("Let's make it fit.", color = White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("A few basics help REPZ shape a realistic routine.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))
        ChoiceSection("EXPERIENCE", listOf("Beginner", "Intermediate", "Advanced"), experience) { experience = it }
        ChoiceSection("WHERE YOU TRAIN", listOf("Home", "Gym"), location) { location = it }
        Text("DAYS PER WEEK", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 10.dp)) {
            (2..5).forEach { day ->
                FilterChip(selected = days == day, onClick = { days = day }, label = { Text("$day") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Lime, selectedLabelColor = Background))
            }
        }
        ChoiceSection("MAIN FOCUS", listOf("Build strength", "Improve fitness", "Move more", "Learn basics"), goal) { goal = it }
        Spacer(Modifier.height(12.dp))
        Text("This is a starter setup. You can add equipment, schedule and movement limitations in your profile as we build the next steps.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(14.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Background), shape = RoundedCornerShape(14.dp)) {
            Text("GENERATE PLAN", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ChoiceSection(title: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.padding(bottom = 16.dp)) {
        Text(title, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        options.forEach { option ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).background(if (selected == option) Color(0xFF26311C) else Surface, RoundedCornerShape(12.dp)).clickable { onSelect(option) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option, color = if (selected == option) Lime else White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                if (selected == option) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Lime, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LibraryScreen() {
    val exercises = listOf(
        "Incline push-up" to "Chest · Shoulders · Triceps",
        "Bodyweight squat" to "Quads · Glutes",
        "Glute bridge" to "Glutes · Hamstrings",
        "Dead bug" to "Core stability",
        "Bird dog" to "Core · Balance",
        "Calf raise" to "Calves"
    )
    PageColumn {
        Spacer(Modifier.height(24.dp))
        Text("EXERCISE LIBRARY", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Text("Move with purpose.", color = White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text("A small starter library. More exercises and instructions are coming.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(exercises.size) { index ->
                Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFF303A25), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Lime, modifier = Modifier.padding(10.dp).size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(exercises[index].first, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(exercises[index].second, color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen() {
    PageColumn {
        Spacer(Modifier.height(24.dp))
        Text("PROGRESS", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Text("Consistency over perfection.", color = White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("YOUR ACTIVITY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(16.dp))
                Text("No workouts logged yet", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Completed sessions will appear here. REPZ is being built one feature at a time.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun ProfileScreen() {
    PageColumn {
        Spacer(Modifier.height(24.dp))
        Text("PROFILE", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Text("Your training context.", color = White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("Personal details are optional unless needed for a safe, useful plan. REPZ won't set weight-loss targets.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(20.dp))
        ProfileInfo("Experience", "Not set")
        ProfileInfo("Equipment", "Not set")
        ProfileInfo("Training location", "Not set")
        ProfileInfo("Available days", "Not set")
        ProfileInfo("Movement limitations", "Add if relevant")
    }
}

@Composable
private fun ProfileInfo(title: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(value, color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
        }
    }
}
