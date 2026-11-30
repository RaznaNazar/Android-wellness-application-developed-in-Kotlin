package com.example.labexam3.ThriveWell.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.data.ThriveWellRepository
import com.google.android.material.button.MaterialButton

/**
 * Fragment for app settings and preferences
 * Provides options for theme, data management, and app information
 */
class SettingsFragment : Fragment() {
    
    private lateinit var repository: ThriveWellRepository
    private lateinit var btnTheme: MaterialButton
    private lateinit var btnExportData: MaterialButton
    private lateinit var btnClearData: MaterialButton
    private lateinit var btnHelp: MaterialButton
    private lateinit var btnShareApp: MaterialButton
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = ThriveWellRepository(requireContext())
        
        // Initialize views
        btnTheme = view.findViewById(R.id.btn_theme)
        btnExportData = view.findViewById(R.id.btn_export_data)
        btnClearData = view.findViewById(R.id.btn_clear_data)
        btnHelp = view.findViewById(R.id.btn_help)
        btnShareApp = view.findViewById(R.id.btn_share_app)
        
        setupClickListeners()
    }
    
    /**
     * Sets up click listeners for all buttons
     */
    private fun setupClickListeners() {
        btnTheme.setOnClickListener {
            showThemeDialog()
        }
        
        btnExportData.setOnClickListener {
            exportData()
        }
        
        btnClearData.setOnClickListener {
            showClearDataConfirmation()
        }
        
        btnHelp.setOnClickListener {
            showHelpDialog()
        }
        
        btnShareApp.setOnClickListener {
            shareApp()
        }
    }
    
    /**
     * Shows theme selection dialog
     */
    private fun showThemeDialog() {
        val themes = arrayOf("Light", "Dark", "System")
        val currentTheme = repository.getUserSettings().theme
        
        val checkedItem = when (currentTheme) {
            "light" -> 0
            "dark" -> 1
            "system" -> 2
            else -> 2
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Choose Theme")
            .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                val selectedTheme = when (which) {
                    0 -> "light"
                    1 -> "dark"
                    2 -> "system"
                    else -> "system"
                }
                
                repository.updateUserSettings { settings ->
                    settings.copy(theme = selectedTheme)
                }
                
                btnTheme.text = themes[which]
                applyTheme(selectedTheme)
                Toast.makeText(context, "Theme changed to ${themes[which]}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Applies the selected theme
     */
    private fun applyTheme(theme: String) {
        // Just save the theme preference
        // The theme will be applied on next app launch
        Toast.makeText(context, "Theme will be applied on next app launch", Toast.LENGTH_LONG).show()
    }
    
    /**
     * Exports user data as a summary
     */
    private fun exportData() {
        val habits = repository.getHabits()
        val moodEntries = repository.getMoodEntries()
        val settings = repository.getUserSettings()
        
        val exportText = buildString {
            appendLine("=== ThriveWell Data Export ===")
            appendLine("Export Date: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date())}")
            appendLine()
            
            appendLine("=== Habits (${habits.size}) ===")
            habits.forEach { habit ->
                appendLine("• ${habit.name}")
                if (habit.description.isNotEmpty()) {
                    appendLine("  ${habit.description}")
                }
            }
            appendLine()
            
            appendLine("=== Mood Entries (${moodEntries.size}) ===")
            moodEntries.takeLast(10).forEach { entry ->
                val date = java.text.SimpleDateFormat("MMM dd, h:mm a", java.util.Locale.getDefault()).format(java.util.Date(entry.timestamp))
                appendLine("• ${entry.emoji} $date")
                if (entry.note.isNotEmpty()) {
                    appendLine("  ${entry.note}")
                }
            }
            appendLine()
            
            appendLine("=== Settings ===")
            appendLine("Hydration Reminders: ${if (settings.hydrationReminderEnabled) "Enabled (${settings.hydrationIntervalMinutes} min)" else "Disabled"}")
            appendLine("Theme: ${settings.theme}")
        }
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, exportText)
            putExtra(Intent.EXTRA_SUBJECT, "ThriveWell Data Export")
        }
        
        startActivity(Intent.createChooser(shareIntent, "Export Data"))
    }
    
    /**
     * Shows confirmation dialog before clearing all data
     */
    private fun showClearDataConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("This will permanently delete all your habits, mood entries, and settings. This action cannot be undone.")
            .setPositiveButton("Clear All") { _, _ ->
                repository.clearAllData()
                Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
                
                // Restart the app or navigate to a welcome screen
                requireActivity().recreate()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Shows help dialog with app information
     */
    private fun showHelpDialog() {
        val helpText = """
            ThriveWell - Your Personal Wellness Companion
            
            Features:
            • Track daily habits and mark completion
            • Log your mood with emoji selection
            • Set hydration reminders
            • View your wellness progress
            
            Tips:
            • Add habits that are meaningful to you
            • Log your mood regularly for better insights
            • Enable hydration reminders to stay healthy
            • Use the home screen widget for quick progress check
            
            Need more help? Contact support through the app store.
        """.trimIndent()
        
        AlertDialog.Builder(requireContext())
            .setTitle("Help & Tips")
            .setMessage(helpText)
            .setPositiveButton("OK", null)
            .show()
    }
    
    /**
     * Shares the app with others
     */
    private fun shareApp() {
        val shareText = """
            🌱 Check out ThriveWell - Your Personal Wellness Companion!
            
            Track your daily habits, log your mood, and stay hydrated with this amazing wellness app.
            
            Features:
            • Daily habit tracking
            • Mood journaling with emojis
            • Hydration reminders
            • Progress visualization
            
            Download it now and start your wellness journey! 💚
        """.trimIndent()
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "ThriveWell - Wellness App")
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share ThriveWell"))
    }
}