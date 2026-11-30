package com.example.labexam3.ThriveWell.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.*
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.data.ThriveWellRepository
import com.example.labexam3.ThriveWell.util.HydrationReminderWorker
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.util.concurrent.TimeUnit

/**
 * Fragment for managing hydration reminders using WorkManager
 * Allows users to set up periodic notifications to remind them to drink water
 */
class HydrationFragment : Fragment() {
    
    private lateinit var repository: ThriveWellRepository
    private lateinit var workManager: WorkManager
    private lateinit var switchEnableReminders: SwitchMaterial
    private lateinit var editInterval: TextInputEditText
    private lateinit var btnSaveSettings: MaterialButton
    private lateinit var btnTestNotification: MaterialButton
    private lateinit var btnStopReminders: MaterialButton
    
    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
        private const val HYDRATION_WORK_NAME = "hydration_reminder_work"
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = ThriveWellRepository(requireContext())
        workManager = WorkManager.getInstance(requireContext())
        
        // Initialize views
        switchEnableReminders = view.findViewById(R.id.switch_enable_reminders)
        editInterval = view.findViewById(R.id.edit_interval)
        btnSaveSettings = view.findViewById(R.id.btn_save_settings)
        btnTestNotification = view.findViewById(R.id.btn_test_notification)
        btnStopReminders = view.findViewById(R.id.btn_stop_reminders)
        
        loadSettings()
        setupClickListeners()
        checkNotificationPermission()
    }
    
    /**
     * Loads current settings and updates UI
     */
    private fun loadSettings() {
        val settings = repository.getUserSettings()
        
        switchEnableReminders.isChecked = settings.hydrationReminderEnabled
        editInterval.setText(settings.hydrationIntervalMinutes.toString())
        
        updateStatusText()
    }
    
    /**
     * Sets up click listeners for UI elements
     */
    private fun setupClickListeners() {
        btnSaveSettings.setOnClickListener {
            saveSettings()
        }
        
        btnTestNotification.setOnClickListener {
            testNotification()
        }
        
        btnStopReminders.setOnClickListener {
            stopAllReminders()
        }
        
        switchEnableReminders.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                checkNotificationPermission()
            } else {
                stopAllReminders()
            }
        }
    }
    
    /**
     * Checks if notification permission is granted
     */
    private fun checkNotificationPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                PERMISSION_REQUEST_CODE
            )
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(context, "Notification permission granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Notification permission denied. Please enable in settings.", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * Saves hydration settings and starts/stops reminders
     */
    private fun saveSettings() {
        val intervalText = editInterval.text.toString()
        
        if (TextUtils.isEmpty(intervalText)) {
            Toast.makeText(context, "Please enter an interval", Toast.LENGTH_SHORT).show()
            return
        }
        
        val intervalMinutes = intervalText.toIntOrNull()
        if (intervalMinutes == null || intervalMinutes < 1) {
            Toast.makeText(context, "Please enter a valid interval (minimum 1 minute)", Toast.LENGTH_SHORT).show()
            return
        }
        
        val isEnabled = switchEnableReminders.isChecked
        
        repository.updateUserSettings { settings ->
            settings.copy(
                hydrationReminderEnabled = isEnabled,
                hydrationIntervalMinutes = intervalMinutes
            )
        }
        
        if (isEnabled) {
            startHydrationReminders(intervalMinutes)
            Toast.makeText(context, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
        } else {
            stopAllReminders()
            Toast.makeText(context, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
        }
        
        updateStatusText()
    }
    
    /**
     * Starts periodic hydration reminders
     */
    private fun startHydrationReminders(intervalMinutes: Int) {
        // Cancel existing work
        workManager.cancelUniqueWork(HYDRATION_WORK_NAME)
        
        // Create periodic work request
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val hydrationWork = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            intervalMinutes.toLong(),
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            HYDRATION_WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            hydrationWork
        )
    }
    
    /**
     * Stops all hydration reminders
     */
    private fun stopAllReminders() {
        workManager.cancelUniqueWork(HYDRATION_WORK_NAME)
        updateStatusText()
    }
    
    /**
     * Tests notification by showing one immediately
     */
    private fun testNotification() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        val testWork = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
            .setConstraints(constraints)
            .build()
        
        workManager.enqueue(testWork)
        Toast.makeText(context, "Test notification sent!", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Updates the status text based on current settings
     */
    private fun updateStatusText() {
        val settings = repository.getUserSettings()
        val statusText = view?.findViewById<android.widget.TextView>(R.id.hydration_status_text)
        
        if (settings.hydrationReminderEnabled) {
            statusText?.text = "Reminders every ${settings.hydrationIntervalMinutes} minutes"
        } else {
            statusText?.text = "Reminders are currently disabled"
        }
    }
}