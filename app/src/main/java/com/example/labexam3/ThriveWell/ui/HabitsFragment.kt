package com.example.labexam3.ThriveWell.ui

import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam3.MainActivity
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.data.ThriveWellRepository
import com.example.labexam3.ThriveWell.model.Habit
import com.example.labexam3.ThriveWell.widget.ThriveWellWidget
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragment for managing daily habits
 * Displays habit list with completion tracking and progress
 */
class HabitsFragment : Fragment() {
    
    private lateinit var repository: ThriveWellRepository
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var fabAddHabit: FloatingActionButton
    private val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = ThriveWellRepository(requireContext())
        
        // Initialize views
        habitsRecyclerView = view.findViewById(R.id.habits_recycler_view)
        fabAddHabit = view.findViewById(R.id.fab_add_habit)
        
        setupRecyclerView()
        setupClickListeners()
        loadHabits()
    }
    
    /**
     * Sets up the RecyclerView for habits list
     */
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            onHabitToggle = { habit ->
                toggleHabitCompletion(habit)
            },
            onHabitEdit = { habit ->
                showEditHabitDialog(habit)
            },
            onHabitDelete = { habit ->
                showDeleteConfirmation(habit)
            }
        )
        
        habitsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }
    
    /**
     * Sets up click listeners for FAB and other UI elements
     */
    private fun setupClickListeners() {
        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    /**
     * Loads habits from repository and updates UI
     */
    private fun loadHabits() {
        val habits = repository.getHabits().filter { it.isActive }
        val todayCompletions = repository.getTodayHabitCompletions()
        
        habitsAdapter.submitList(habits.map { habit ->
            val completion = todayCompletions.find { it.habitId == habit.id }
            HabitItem(habit, completion?.isCompleted ?: false)
        })
        
        updateProgress(habits, todayCompletions)
        updateEmptyState(habits.isEmpty())
    }
    
    /**
     * Updates the progress display
     */
    private fun updateProgress(habits: List<Habit>, completions: List<com.example.labexam3.ThriveWell.model.HabitCompletion>) {
        val progressText = view?.findViewById<android.widget.TextView>(R.id.progress_text)
        val progressBar = view?.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progress_bar)
        
        if (habits.isEmpty()) {
            progressText?.text = "No habits yet"
            progressBar?.progress = 0
            return
        }
        
        val completedCount = habits.count { habit ->
            completions.any { completion ->
                completion.habitId == habit.id && completion.isCompleted
            }
        }
        
        val progressPercentage = (completedCount.toFloat() / habits.size * 100).toInt()
        progressText?.text = "$completedCount/${habits.size} habits completed"
        progressBar?.progress = progressPercentage
    }
    
    /**
     * Updates empty state visibility
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        val emptyState = view?.findViewById<View>(R.id.empty_state)
        emptyState?.visibility = if (isEmpty) View.VISIBLE else View.GONE
        habitsRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    /**
     * Shows dialog to add a new habit
     */
    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.edit_habit_name)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.edit_habit_description)
        
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_habit)
            .setView(dialogView)
            .setPositiveButton(R.string.save_habit) { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                
                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val habit = Habit(
                    name = name,
                    description = description
                )
                
                repository.addHabit(habit)
                loadHabits()
                updateWidget()
                Toast.makeText(context, "Habit added successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Shows dialog to edit an existing habit
     */
    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.edit_habit_name)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.edit_habit_description)
        
        nameEditText.setText(habit.name)
        descriptionEditText.setText(habit.description)
        
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.edit_habit)
            .setView(dialogView)
            .setPositiveButton(R.string.save_habit) { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                
                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val updatedHabit = habit.copy(
                    name = name,
                    description = description
                )
                
                repository.updateHabit(updatedHabit)
                loadHabits()
                updateWidget()
                Toast.makeText(context, "Habit updated successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Shows confirmation dialog before deleting a habit
     */
    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete \"${habit.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                repository.deleteHabit(habit.id)
                loadHabits()
                updateWidget()
                Toast.makeText(context, "Habit deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Toggles habit completion for today
     */
    private fun toggleHabitCompletion(habit: Habit) {
        val isCompleted = repository.toggleHabitCompletion(habit.id, today)
        loadHabits()
        
        // Update widget after habit completion
        updateWidget()
        
        val message = if (isCompleted) {
            "Great job! \"${habit.name}\" marked as complete"
        } else {
            "\"${habit.name}\" marked as incomplete"
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Updates the ThriveWell widget
     */
    private fun updateWidget() {
        val context = requireContext()
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetProvider = ComponentName(context, ThriveWellWidget::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(widgetProvider)
        
        if (widgetIds.isNotEmpty()) {
            ThriveWellWidget.updateAppWidget(context, appWidgetManager, widgetIds[0])
        }
    }
    
    /**
     * Data class for habit items with completion status
     */
    data class HabitItem(
        val habit: Habit,
        val isCompleted: Boolean
    )
}