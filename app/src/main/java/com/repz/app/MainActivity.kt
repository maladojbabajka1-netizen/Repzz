package com.repz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var profile by remember { mutableStateOf(RepzData.loadProfile(context)) }
    var history by remember { mutableStateOf(RepzData.loadHistory(context)) }
    var plan by remember { mutableStateOf(RepzData.makePlan(profile)) }
    var planCreated by remember { mutableStateOf(false) }
    var activeWorkout by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Lime, background = Background, surface = Surface,
        onPrimary = Background, onBackground = White, onSurface = White
    )) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                if (!activeWorkout && selectedExercise == null) {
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
                                    selectedIconColor = Lime, selectedTextColor = Lime,
                                    indicatorColor = Color(0xFF303A25),
                                    unselectedIconColor = Muted, unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when {
                    activeWorkout -> WorkoutScreen(
                        exercises = plan,
                        onFinish = { completed, minutes ->
                            val record = WorkoutRecord(
                                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                                minutes.coerceAtLeast(1), completed
                            )
                            RepzData.saveWorkout(context, record)
                            history = RepzData.loadHistory(context)
                            activeWorkout = false
                            selectedTab = 3
                        },
                        onCancel = { activeWorkout = false }
                    )
                    selectedExercise != null -> ExerciseDetailScreen(selectedExercise!!) { selectedExercise = null }
                    else -> when (selectedTab) {
                        0 -> HomeScreen(profile, history) { selectedTab = 1 }
                        1 -> PlanScreen(
                            profile = profile,
                            plan = plan,
                            planCreated = planCreated,
                            onGenerate = {
                                plan = RepzData.makePlan(profile)
                                planCreated = true
                            },
                            onStart = { activeWorkout = true }
                        )
                        2 -> LibraryScreen(onSelect = { selectedExercise = it })
                        3 -> ProgressScreen(history)
                        else -> ProfileScreen(
                            profile = profile,
                            onChange = { profile = it },
                            onSave = {
                                RepzData.saveProfile(context, profile)
                                plan = RepzData.makePlan(profile)
                                planCreated = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        content = content
    )
}

@Composable
private fun Header(kicker: String, title: String, subtitle: String? = null) {
    Spacer(Modifier.height(24.dp))
    Text(kicker, color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Spacer(Modifier.height(10.dp))
    Text(title, color = White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
    if (subtitle != null) {
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun HomeScreen(profile: UserProfile, history: List<WorkoutRecord>, onStart: () -> Unit) {
    val totalMinutes = history.sumOf { it.minutes }
    PageColumn {
        Header("REPZ", "BUILD YOUR\nNEXT REP.", "A training space built around your schedule and experience.")
        Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR TRAINING PLAN", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFF303A25), shape = CircleShape) {
                        Text("READY", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(profile.goal, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("${profile.days} days/week · ${profile.location} · ${profile.minutes} min/session", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                PrimaryButton("OPEN YOUR PLAN", onStart)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("YOUR TRAINING SPACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            StatCard(history.size.toString(), "Workouts", Modifier.weight(1f))
            StatCard("${history.size} ", "Sessions", Modifier.weight(1f))
            StatCard("${totalMinutes}m", "Active", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("RECENT ACTIVITY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) InfoCard("No sessions yet", "Your completed workouts will show up here.")
        else history.take(2).forEach { HistoryRow(it) }
        Spacer(Modifier.height(24.dp))
        Text("Small steps. Consistent reps. Long-term progress.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(13.dp)) {
            Text(value, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PlanScreen(
    profile: UserProfile, plan: List<Exercise>, planCreated: Boolean,
    onGenerate: () -> Unit, onStart: () -> Unit
) {
    PageColumn {
        Header("YOUR PLAN", "Let's make it fit.", "Your routine uses your preferences and the built-in exercise library.")
        InfoCard("Your setup", "${profile.experience} · ${profile.location} · ${profile.days} days/week · ${profile.minutes} minutes")
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (planCreated) "REGENERATE PLAN" else "GENERATE MY PLAN", onGenerate)
        Spacer(Modifier.height(18.dp))
        if (planCreated) {
            Text("YOUR SESSION", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            plan.forEachIndexed { index, exercise -> ExerciseRow(exercise, index + 1) {} }
            Spacer(Modifier.height(14.dp))
            if (plan.isNotEmpty()) PrimaryButton("START WORKOUT", onStart)
            if (profile.limitations.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                InfoCard("Movement limitation noted", "This is a basic template, not medical clearance. Skip any movement that causes discomfort and get guidance from a qualified adult or healthcare professional before exercising with an injury.")
            }
        } else {
            InfoCard("Ready when you are", "Tap generate to create a simple session. You can edit your preferences in Profile.")
        }
        Spacer(Modifier.height(20.dp))
        Text("Plans are general fitness suggestions, not medical advice. Stop if you feel pain, dizziness or unwell.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun LibraryScreen(onSelect: (Exercise) -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    val categories = listOf("All", "Upper body", "Lower body", "Core", "Mobility")
    val filtered = RepzData.exercises.filter {
        (category == "All" || it.category == category) &&
            (it.name.contains(query, true) || it.muscles.contains(query, true) || it.equipment.contains(query, true))
    }
    PageColumn {
        Header("EXERCISE LIBRARY", "Move with purpose.", "Search exercises, filter by area and open each movement for instructions.")
        OutlinedTextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search exercises...", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
            singleLine = true, shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Lime, unfocusedBorderColor = Surface,
                focusedTextColor = White, unfocusedTextColor = White
            )
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { item ->
                FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Lime, selectedLabelColor = Background))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) InfoCard("No matches", "Try another search or category.")
        filtered.forEach { exercise -> ExerciseRow(exercise, null) { onSelect(exercise) } }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ExerciseRow(exercise: Exercise, number: Int?, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onClick() }
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF303A25), shape = RoundedCornerShape(10.dp)) {
                Text(number?.toString() ?: "↗", color = Lime, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(exercise.name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(exercise.muscles, color = Muted, fontSize = 11.sp)
                Text("${exercise.level} · ${exercise.equipment}", color = Muted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun ExerciseDetailScreen(exercise: Exercise, onBack: () -> Unit) {
    PageColumn {
        Spacer(Modifier.height(24.dp))
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text(" BACK") }
        Spacer(Modifier.height(12.dp))
        Text(exercise.category.uppercase(), color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text(exercise.name, color = White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(exercise.muscles, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        InfoCard("ABOUT THIS MOVEMENT", exercise.description)
        Spacer(Modifier.height(18.dp))
        Text("HOW TO DO IT", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        exercise.steps.forEachIndexed { index, step ->
            Row(Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.Top) {
                Text("${index + 1}.", color = Lime, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(step, color = White, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Use a comfortable range of motion. Stop if you feel pain or become unwell.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WorkoutScreen(
    exercises: List<Exercise>,
    onFinish: (Int, Int) -> Unit,
    onCancel: () -> Unit
) {
    val startedAt = remember { System.currentTimeMillis() }
    var checked by remember { mutableStateOf(setOf<String>()) }
    Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Spacer(Modifier.height(18.dp))
        TextButton(onClick = onCancel) { Icon(Icons.Default.Close, null); Text(" END SESSION") }
        Text("WORKOUT IN PROGRESS", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text("One rep at a time.", color = White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text("${checked.size} of ${exercises.size} movements completed", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        LinearProgressIndicator(
            progress = { if (exercises.isEmpty()) 0f else checked.size.toFloat() / exercises.size },
            modifier = Modifier.fillMaxWidth().height(7.dp),
            color = Lime, trackColor = Surface
        )
        Spacer(Modifier.height(20.dp))
        exercises.forEach { exercise ->
            Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                Row(Modifier.fillMaxWidth().clickable {
                    checked = if (exercise.id in checked) checked - exercise.id else checked + exercise.id
                }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = exercise.id in checked, onCheckedChange = { value ->
                        checked = if (value) checked + exercise.id else checked - exercise.id
                    }, colors = CheckboxDefaults.colors(checkedColor = Lime, checkmarkColor = Background))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, color = White, fontWeight = FontWeight.SemiBold)
                        Text(exercise.muscles, color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("FINISH & SAVE WORKOUT") {
            val minutes = ((System.currentTimeMillis() - startedAt) / 60000L).toInt().coerceAtLeast(1)
            onFinish(checked.size, minutes)
        }
        Spacer(Modifier.height(8.dp))
        Text("Only mark movements you actually completed. It's fine to stop early.", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProgressScreen(history: List<WorkoutRecord>) {
    val totalMinutes = history.sumOf { it.minutes }
    val totalExercises = history.sumOf { it.exercises }
    PageColumn {
        Header("PROGRESS", "Consistency over perfection.", "A simple record of the sessions you complete in REPZ.")
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            StatCard(history.size.toString(), "Sessions", Modifier.weight(1f))
            StatCard("${totalMinutes}m", "Total time", Modifier.weight(1f))
            StatCard(totalExercises.toString(), "Movements", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("WORKOUT HISTORY", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        if (history.isEmpty()) InfoCard("No workouts logged yet", "Finish a session to start building your activity history.")
        history.forEach { HistoryRow(it) }
        Spacer(Modifier.height(18.dp))
        Text("Progress is more than numbers. Rest, recovery and consistency matter too.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun HistoryRow(record: WorkoutRecord) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, null, tint = Lime)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(record.date, color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("${record.exercises} movements completed", color = Muted, fontSize = 11.sp)
            }
            Text("${record.minutes} min", color = Lime, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfileScreen(profile: UserProfile, onChange: (UserProfile) -> Unit, onSave: () -> Unit) {
    PageColumn {
        Header("PROFILE", "Your training context.", "Edit your preferences. These settings are saved on this device.")
        Text("EXPERIENCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        ChoiceSection(listOf("Beginner", "Intermediate", "Advanced"), profile.experience) { onChange(profile.copy(experience = it)) }
        Text("TRAINING LOCATION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        ChoiceSection(listOf("Home", "Gym"), profile.location) { onChange(profile.copy(location = it)) }
        Text("MAIN FOCUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        ChoiceSection(listOf("Build strength", "Improve fitness", "Move more", "Learn basics"), profile.goal) { onChange(profile.copy(goal = it)) }
        Text("EQUIPMENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        ChoiceSection(listOf("No equipment", "Basic equipment", "Full gym"), profile.equipment) { onChange(profile.copy(equipment = it)) }
        Text("DAYS PER WEEK", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (2..5).forEach { day ->
                FilterChip(selected = profile.days == day, onClick = { onChange(profile.copy(days = day)) }, label = { Text("$day days") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Lime, selectedLabelColor = Background))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("SESSION LENGTH", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 20, 30, 45).forEach { mins ->
                FilterChip(selected = profile.minutes == mins, onClick = { onChange(profile.copy(minutes = mins)) }, label = { Text("${mins}m") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Lime, selectedLabelColor = Background))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("MOVEMENT LIMITATIONS / INJURIES", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        OutlinedTextField(
            value = profile.limitations, onValueChange = { onChange(profile.copy(limitations = it)) },
            modifier = Modifier.fillMaxWidth(), minLines = 2,
            placeholder = { Text("Optional: e.g. recovering from a foot injury", color = Muted) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Lime, unfocusedBorderColor = Surface, focusedTextColor = White, unfocusedTextColor = White)
        )
        Spacer(Modifier.height(10.dp))
        Text("REPZ does not diagnose injuries or prescribe weight-loss targets. Don't train through pain; get appropriate guidance before returning from an injury.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.height(18.dp))
        PrimaryButton("SAVE PROFILE", onSave)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChoiceSection(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.padding(top = 7.dp, bottom = 14.dp)) {
        options.forEach { option ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    .background(if (selected == option) Color(0xFF26311C) else Surface, RoundedCornerShape(12.dp))
                    .clickable { onSelect(option) }.padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option, color = if (selected == option) Lime else White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                if (selected == option) Icon(Icons.Default.CheckCircle, null, tint = Lime, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(body, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Background),
        shape = RoundedCornerShape(14.dp)) {
        Text(label, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp)
        Spacer(Modifier.width(7.dp))
        Icon(Icons.Default.ArrowForward, null)
    }
}
