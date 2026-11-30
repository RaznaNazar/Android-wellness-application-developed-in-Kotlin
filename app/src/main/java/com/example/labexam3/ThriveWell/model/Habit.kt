package com.example.labexam3.ThriveWell.model

import java.util.Date

/**
 * Data class representing a daily wellness habit
 * @param id Unique identifier for the habit
 * @param name Name of the habit (e.g., "Drink Water", "Meditate")
 * @param description Optional description of the habit
 * @param createdAt Date when the habit was created
 * @param isActive Whether the habit is currently active
 */
data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdAt: Date = Date(),
    val isActive: Boolean = true
)

/**
 * Data class representing habit completion for a specific date
 * @param habitId ID of the habit
 * @param date Date of completion
 * @param isCompleted Whether the habit was completed on this date
 * @param completedAt Timestamp when marked as completed
 */
data class HabitCompletion(
    val habitId: String,
    val date: String, // Format: "yyyy-MM-dd"
    val isCompleted: Boolean = false,
    val completedAt: Long = System.currentTimeMillis()
)

