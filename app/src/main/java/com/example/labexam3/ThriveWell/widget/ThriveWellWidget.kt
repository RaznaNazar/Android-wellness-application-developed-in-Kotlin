package com.example.labexam3.ThriveWell.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.labexam3.MainActivity
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.data.ThriveWellRepository

/**
 * Home screen widget showing today's habit completion percentage
 * Updates automatically and provides quick access to the app
 */
class ThriveWellWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val repository = ThriveWellRepository(context)
            val habits = repository.getHabits().filter { it.isActive }
            val todayCompletions = repository.getTodayHabitCompletions()
            
            val completedCount = habits.count { habit ->
                todayCompletions.any { completion ->
                    completion.habitId == habit.id && completion.isCompleted
                }
            }
            
            val progressPercentage = if (habits.isEmpty()) 0 else (completedCount.toFloat() / habits.size * 100).toInt()
            
            // Construct the RemoteViews object
            val views = RemoteViews(context.packageName, R.layout.widget_thrivewell)
            
            // Update text
            views.setTextViewText(R.id.widget_title, "ThriveWell")
            views.setTextViewText(R.id.widget_progress_text, "$completedCount/${habits.size}")
            views.setTextViewText(R.id.widget_percentage, "$progressPercentage%")
            
            // Update progress bar
            views.setProgressBar(R.id.widget_progress_bar, 100, progressPercentage, false)
            
            // Set click intent to open the app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
            
            // Instruct the widget manager to update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}