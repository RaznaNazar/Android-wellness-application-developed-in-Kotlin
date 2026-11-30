package com.example.labexam3.ThriveWell.data

import android.content.Context
import android.content.SharedPreferences
import com.example.labexam3.ThriveWell.model.Habit
import com.example.labexam3.ThriveWell.model.HabitCompletion
import com.example.labexam3.ThriveWell.model.MoodEntry
import com.example.labexam3.ThriveWell.model.UserSettings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repository class for managing all app data using SharedPreferences
 * Handles persistence of habits, mood entries, and user settings
 */
class ThriveWellRepository(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "thrivewell_prefs"
        private const val KEY_HABITS = "habits"
        private const val KEY_HABIT_COMPLETIONS = "habit_completions"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_USER_SETTINGS = "user_settings"
    }
    
    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val habitsJson = gson.toJson(habits)
        prefs.edit().putString(KEY_HABITS, habitsJson).apply()
    }
    
    fun getHabits(): List<Habit> {
        val habitsJson = prefs.getString(KEY_HABITS, null)
        return if (habitsJson != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(habitsJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    fun addHabit(habit: Habit): Habit {
        val habits = getHabits().toMutableList()
        val newHabit = habit.copy(id = UUID.randomUUID().toString())
        habits.add(newHabit)
        saveHabits(habits)
        return newHabit
    }
    
    fun updateHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            saveHabits(habits)
        }
    }
    
    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
        
        // Also remove all completions for this habit
        val completions = getHabitCompletions().toMutableList()
        completions.removeAll { it.habitId == habitId }
        saveHabitCompletions(completions)
    }
    
    // Habit Completion Management
    fun saveHabitCompletions(completions: List<HabitCompletion>) {
        val completionsJson = gson.toJson(completions)
        prefs.edit().putString(KEY_HABIT_COMPLETIONS, completionsJson).apply()
    }
    
    fun getHabitCompletions(): List<HabitCompletion> {
        val completionsJson = prefs.getString(KEY_HABIT_COMPLETIONS, null)
        return if (completionsJson != null) {
            val type = object : TypeToken<List<HabitCompletion>>() {}.type
            gson.fromJson(completionsJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    fun toggleHabitCompletion(habitId: String, date: String): Boolean {
        val completions = getHabitCompletions().toMutableList()
        val existingCompletion = completions.find { it.habitId == habitId && it.date == date }
        
        return if (existingCompletion != null) {
            // Toggle existing completion
            val updatedCompletion = existingCompletion.copy(
                isCompleted = !existingCompletion.isCompleted,
                completedAt = System.currentTimeMillis()
            )
            val index = completions.indexOf(existingCompletion)
            completions[index] = updatedCompletion
            saveHabitCompletions(completions)
            updatedCompletion.isCompleted
        } else {
            // Create new completion
            val newCompletion = HabitCompletion(
                habitId = habitId,
                date = date,
                isCompleted = true,
                completedAt = System.currentTimeMillis()
            )
            completions.add(newCompletion)
            saveHabitCompletions(completions)
            true
        }
    }
    
    fun getHabitCompletionForDate(habitId: String, date: String): HabitCompletion? {
        return getHabitCompletions().find { it.habitId == habitId && it.date == date }
    }
    
    fun getTodayHabitCompletions(): List<HabitCompletion> {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return getHabitCompletions().filter { it.date == today }
    }
    
    // Mood Entry Management
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val entriesJson = gson.toJson(entries)
        prefs.edit().putString(KEY_MOOD_ENTRIES, entriesJson).apply()
    }
    
    fun getMoodEntries(): List<MoodEntry> {
        val entriesJson = prefs.getString(KEY_MOOD_ENTRIES, null)
        return if (entriesJson != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(entriesJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    fun addMoodEntry(entry: MoodEntry): MoodEntry {
        val entries = getMoodEntries().toMutableList()
        val newEntry = entry.copy(
            id = UUID.randomUUID().toString(),
            date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            timestamp = System.currentTimeMillis()
        )
        entries.add(newEntry)
        saveMoodEntries(entries)
        return newEntry
    }
    
    fun getMoodEntriesForDate(date: String): List<MoodEntry> {
        return getMoodEntries().filter { it.date == date }
    }
    
    fun getMoodEntriesForWeek(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        val weekAgo = calendar.apply { add(Calendar.DAY_OF_YEAR, -7) }.time
        return getMoodEntries().filter { it.timestamp >= weekAgo.time }
    }
    
    // User Settings Management
    fun saveUserSettings(settings: UserSettings) {
        val settingsJson = gson.toJson(settings)
        prefs.edit().putString(KEY_USER_SETTINGS, settingsJson).apply()
    }
    
    fun getUserSettings(): UserSettings {
        val settingsJson = prefs.getString(KEY_USER_SETTINGS, null)
        return if (settingsJson != null) {
            gson.fromJson(settingsJson, UserSettings::class.java) ?: UserSettings()
        } else {
            UserSettings()
        }
    }
    
    fun updateUserSettings(update: (UserSettings) -> UserSettings) {
        val currentSettings = getUserSettings()
        val updatedSettings = update(currentSettings)
        saveUserSettings(updatedSettings)
    }
    
    // Utility methods
    fun getTodayProgress(): Float {
        val habits = getHabits().filter { it.isActive }
        if (habits.isEmpty()) return 0f
        
        val todayCompletions = getTodayHabitCompletions()
        val completedCount = habits.count { habit ->
            todayCompletions.any { completion ->
                completion.habitId == habit.id && completion.isCompleted
            }
        }
        
        return completedCount.toFloat() / habits.size
    }
    
    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}









