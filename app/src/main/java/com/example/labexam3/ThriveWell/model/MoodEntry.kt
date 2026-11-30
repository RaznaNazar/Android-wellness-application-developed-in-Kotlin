package com.example.labexam3.ThriveWell.model

import java.util.Date

/**
 * Data class representing a mood journal entry
 * @param id Unique identifier for the mood entry
 * @param emoji Emoji representing the mood
 * @param note Optional note about the mood
 * @param date Date when the mood was logged
 * @param timestamp Exact timestamp of the entry
 */
data class MoodEntry(
    val id: String = "",
    val emoji: String = "😊",
    val note: String = "",
    val date: String = "", // Format: "yyyy-MM-dd"
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Enum class for predefined mood emojis
 */
enum class MoodEmoji(val emoji: String, val description: String) {
    VERY_HAPPY("😄", "Very Happy"),
    HAPPY("😊", "Happy"),
    NEUTRAL("😐", "Neutral"),
    SAD("😢", "Sad"),
    VERY_SAD("😭", "Very Sad"),
    ANGRY("😠", "Angry"),
    ANXIOUS("😰", "Anxious"),
    EXCITED("🤩", "Excited"),
    TIRED("😴", "Tired"),
    STRESSED("😤", "Stressed"),
    CALM("😌", "Calm"),
    GRATEFUL("🙏", "Grateful")
}

