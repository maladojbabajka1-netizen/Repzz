package com.repz.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Exercise(
    val id: String,
    val name: String,
    val muscles: String,
    val equipment: String,
    val level: String,
    val category: String,
    val description: String,
    val steps: List<String>
)

data class UserProfile(
    val experience: String = "Beginner",
    val location: String = "Home",
    val days: Int = 3,
    val goal: String = "Build strength",
    val equipment: String = "No equipment",
    val minutes: Int = 30,
    val limitations: String = ""
)

data class WorkoutRecord(
    val date: String,
    val minutes: Int,
    val exercises: Int
)

object RepzData {
    val exercises = listOf(
        Exercise("incline_pushup", "Incline push-up", "Chest · Shoulders · Triceps", "Stable raised surface", "Beginner", "Upper body", "A push-up variation with your hands on a stable, secure raised surface.", listOf("Place hands on a stable surface around waist or chest height.", "Keep your body in a straight line.", "Bend elbows and lower your chest under control.", "Press away smoothly. Stop if anything hurts.")),
        Exercise("wall_pushup", "Wall push-up", "Chest · Shoulders · Triceps", "Wall", "Beginner", "Upper body", "A gentle push-up variation performed against a wall.", listOf("Stand an arm's length from a clear wall.", "Place hands on the wall at chest height.", "Bend elbows to bring your chest closer.", "Push back to the starting position.")),
        Exercise("knee_pushup", "Knee push-up", "Chest · Shoulders · Triceps", "None", "Beginner", "Upper body", "A floor push-up variation with knees supported.", listOf("Start on hands and knees on a comfortable surface.", "Keep a straight line from shoulders to knees.", "Lower your chest under control.", "Press back up without forcing the movement.")),
        Exercise("bodyweight_squat", "Bodyweight squat", "Quads · Glutes", "None", "Beginner", "Lower body", "A basic squat using body weight only.", listOf("Stand with feet at a comfortable width.", "Sit hips back and bend knees within a comfortable range.", "Keep feet planted and chest relaxed.", "Stand up smoothly. Stop if you feel pain.")),
        Exercise("glute_bridge", "Glute bridge", "Glutes · Hamstrings", "Floor mat optional", "Beginner", "Lower body", "A floor-based hip extension exercise.", listOf("Lie on your back with knees bent and feet supported.", "Gently tighten your glutes.", "Lift hips to a comfortable height.", "Lower slowly. Avoid arching your lower back.")),
        Exercise("dead_bug", "Dead bug", "Core stability", "Floor mat optional", "Beginner", "Core", "A controlled core stability exercise.", listOf("Lie on your back with arms raised and knees bent.", "Brace gently without holding your breath.", "Lower one arm and the opposite leg slowly.", "Return and alternate sides while keeping your back comfortable.")),
        Exercise("bird_dog", "Bird dog", "Core · Back · Balance", "Floor mat optional", "Beginner", "Core", "A controlled stability movement on hands and knees.", listOf("Start on hands and knees.", "Extend one arm and the opposite leg only as far as comfortable.", "Keep hips level and avoid twisting.", "Return slowly and switch sides.")),
        Exercise("calf_raise", "Calf raise", "Calves", "Wall for balance", "Beginner", "Lower body", "A standing calf exercise.", listOf("Stand near a wall or sturdy support.", "Rise onto the balls of your feet only if comfortable.", "Pause briefly.", "Lower slowly. Skip if your foot or ankle is injured or painful.")),
        Exercise("shoulder_tap", "Shoulder tap", "Core · Shoulders", "None", "Intermediate", "Core", "A plank stability drill.", listOf("Start in a comfortable high plank position.", "Widen your feet for stability.", "Tap one shoulder with the opposite hand.", "Alternate slowly without rocking your hips.")),
        Exercise("marching", "Easy standing march", "General movement", "None", "Beginner", "Mobility", "A low-intensity movement to warm up, only if standing and walking are comfortable.", listOf("Stand near a stable support if needed.", "Lift one foot a small amount, then lower it.", "Alternate at an easy pace.", "Skip this if you have foot, ankle, knee or balance symptoms."))
    )

    fun loadProfile(context: Context): UserProfile {
        val p = context.getSharedPreferences("repz", Context.MODE_PRIVATE)
        return UserProfile(
            experience = p.getString("experience", "Beginner") ?: "Beginner",
            location = p.getString("location", "Home") ?: "Home",
            days = p.getInt("days", 3),
            goal = p.getString("goal", "Build strength") ?: "Build strength",
            equipment = p.getString("equipment", "No equipment") ?: "No equipment",
            minutes = p.getInt("minutes", 30),
            limitations = p.getString("limitations", "") ?: ""
        )
    }

    fun saveProfile(context: Context, profile: UserProfile) {
        context.getSharedPreferences("repz", Context.MODE_PRIVATE).edit()
            .putString("experience", profile.experience)
            .putString("location", profile.location)
            .putInt("days", profile.days)
            .putString("goal", profile.goal)
            .putString("equipment", profile.equipment)
            .putInt("minutes", profile.minutes)
            .putString("limitations", profile.limitations)
            .apply()
    }

    fun loadHistory(context: Context): List<WorkoutRecord> {
        val raw = context.getSharedPreferences("repz", Context.MODE_PRIVATE).getString("history", "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                WorkoutRecord(item.optString("date"), item.optInt("minutes"), item.optInt("exercises"))
            }.reversed()
        } catch (_: Exception) { emptyList() }
    }

    fun saveWorkout(context: Context, record: WorkoutRecord) {
        val history = loadHistory(context).reversed().takeLast(99).toMutableList()
        history.add(record)
        val array = JSONArray()
        history.forEach {
            array.put(JSONObject().put("date", it.date).put("minutes", it.minutes).put("exercises", it.exercises))
        }
        context.getSharedPreferences("repz", Context.MODE_PRIVATE).edit().putString("history", array.toString()).apply()
    }

    fun makePlan(profile: UserProfile): List<Exercise> {
        val limited = profile.limitations.isNotBlank()
        val footRelated = profile.limitations.contains(Regex("foot|ankle|knee|leg|injur|pain", RegexOption.IGNORE_CASE))
        val available = exercises.filter { exercise ->
            (!footRelated || exercise.category != "Lower body") &&
            (profile.equipment != "No equipment" || exercise.equipment == "None" || exercise.equipment.contains("mat", true))
        }
        val preferred = when (profile.goal) {
            "Improve fitness" -> listOf("dead_bug", "bird_dog", "wall_pushup", "glute_bridge")
            "Move more" -> listOf("bird_dog", "dead_bug", "wall_pushup", "glute_bridge")
            "Learn basics" -> listOf("wall_pushup", "dead_bug", "bird_dog", "glute_bridge")
            else -> listOf("incline_pushup", "bodyweight_squat", "glute_bridge", "dead_bug", "bird_dog")
        }
        val selected = preferred.mapNotNull { id -> available.find { it.id == id } }.distinct()
        val fallback = available.filter { it.level == "Beginner" }
        return (selected + fallback).distinctBy { it.id }.take(if (profile.minutes <= 20) 3 else 5)
    }
}
