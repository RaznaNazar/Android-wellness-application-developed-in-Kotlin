package com.example.labexam3.ThriveWell.model

/**
 * Data class representing user settings and preferences
 * @param hydrationReminderEnabled Whether hydration reminders are enabled
 * @param hydrationIntervalMinutes Interval between hydration reminders in minutes
 * @param notificationTime Time of day for daily notifications (24-hour format)
 * @param theme Theme preference (light/dark/system)
 * @param firstLaunch Whether this is the user's first launch
 */
data class UserSettings(
    val hydrationReminderEnabled: Boolean = false,
    val hydrationIntervalMinutes: Int = 60,
    val notificationTime: String = "09:00",
    val theme: String = "system",
    val firstLaunch: Boolean = true
)

