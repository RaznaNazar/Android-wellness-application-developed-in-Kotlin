package com.example.labexam3.ThriveWell.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.data.ThriveWellRepository
import com.example.labexam3.ThriveWell.model.MoodEmoji
import com.example.labexam3.ThriveWell.model.MoodEntry
import com.google.android.material.button.MaterialButton
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragment for mood journaling with emoji selector
 * Allows users to log their daily moods and view mood history
 */
class MoodFragment : Fragment() {
    
    private lateinit var repository: ThriveWellRepository
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var moodRecyclerView: RecyclerView
    private lateinit var btnAddMood: MaterialButton
    private lateinit var moodChart: LineChart
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = ThriveWellRepository(requireContext())
        
        // Initialize views
        moodRecyclerView = view.findViewById(R.id.mood_recycler_view)
        btnAddMood = view.findViewById(R.id.btn_add_mood)
        moodChart = view.findViewById(R.id.mood_chart)
        
        setupRecyclerView()
        setupClickListeners()
        loadMoodEntries()
        renderMoodChart()
    }
    
    /**
     * Sets up the RecyclerView for mood entries
     */
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            onMoodShare = { moodEntry ->
                shareMoodEntry(moodEntry)
            }
        )
        
        moodRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }
    
    /**
     * Sets up click listeners
     */
    private fun setupClickListeners() {
        btnAddMood.setOnClickListener {
            showAddMoodDialog()
        }
    }
    
    /**
     * Loads mood entries from repository and updates UI
     */
    private fun loadMoodEntries() {
        val moodEntries = repository.getMoodEntries().sortedByDescending { it.timestamp }
        moodAdapter.submitList(moodEntries)
        updateEmptyState(moodEntries.isEmpty())
    }

    /**
     * Renders last 7 days of mood values on a line chart
     */
    private fun renderMoodChart() {
        val calendar = Calendar.getInstance()
        // Build last 7 days labels and values
        val dateFormat = java.text.SimpleDateFormat("MM/dd", Locale.getDefault())
        val dayKeyFormat = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()

        // Map emojis to ordinal mood values 1..5
        fun emojiToScore(emoji: String): Int = when (emoji) {
            MoodEmoji.VERY_SAD.emoji -> 1
            MoodEmoji.SAD.emoji -> 2
            MoodEmoji.NEUTRAL.emoji -> 3
            MoodEmoji.HAPPY.emoji -> 4
            MoodEmoji.VERY_HAPPY.emoji -> 5
            else -> 3
        }

        // Aggregate by latest mood per day
        val all = repository.getMoodEntries()
        val latestPerDay: Map<String, MoodEntry> = all
            .groupBy { it.date }
            .mapValues { (_, list) -> list.maxByOrNull { it.timestamp }!! }

        for (i in 6 downTo 0) {
            val dayCal = calendar.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_YEAR, -i)
            val key = dayKeyFormat.format(dayCal.time)
            val label = dateFormat.format(dayCal.time)
            labels.add(label)

            val value = latestPerDay[key]?.let { emojiToScore(it.emoji) } ?: 0
            entries.add(Entry((6 - i).toFloat(), value.toFloat()))
        }

        val dataSet = LineDataSet(entries, "Mood (last 7 days)").apply {
            setDrawCircles(true)
            circleRadius = 3f
            color = resources.getColor(R.color.accent_colour, null)
            setCircleColor(resources.getColor(R.color.accent_colour, null))
            lineWidth = 2f
            valueTextSize = 8f
            setDrawFilled(false)
        }

        moodChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 5f
            axisLeft.granularity = 1f
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f
            xAxis.labelCount = labels.size
            xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val idx = value.toInt()
                    return labels.getOrNull(idx) ?: ""
                }
            }
            data = LineData(dataSet)
            invalidate()
        }
    }
    
    /**
     * Updates empty state visibility
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        val emptyState = view?.findViewById<View>(R.id.empty_state)
        emptyState?.visibility = if (isEmpty) View.VISIBLE else View.GONE
        moodRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    /**
     * Shows dialog to add a new mood entry
     */
    private fun showAddMoodDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_mood, null)
        val noteEditText = dialogView.findViewById<EditText>(R.id.edit_mood_note)
        val emojiGrid = dialogView.findViewById<GridLayout>(R.id.emoji_grid)
        
        setupEmojiGrid(emojiGrid, noteEditText)
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_mood)
            .setView(dialogView)
            .setPositiveButton(R.string.save_mood) { _, _ ->
                val note = noteEditText.text.toString().trim()
                val selectedEmoji = getSelectedEmoji(emojiGrid)
                
                val moodEntry = MoodEntry(
                    emoji = selectedEmoji,
                    note = note
                )
                
                repository.addMoodEntry(moodEntry)
                loadMoodEntries()
                Toast.makeText(context, "Mood logged successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Sets up the emoji selection grid
     */
    private fun setupEmojiGrid(gridLayout: GridLayout, noteEditText: EditText) {
        gridLayout.removeAllViews()
        
        MoodEmoji.values().forEach { moodEmoji ->
            val emojiButton = Button(context).apply {
                text = moodEmoji.emoji
                textSize = 20f
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    setMargins(8, 8, 8, 8)
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED, 1f
                    )
                }
                setOnClickListener {
                    // Remove selection from other buttons
                    for (i in 0 until gridLayout.childCount) {
                        val child = gridLayout.getChildAt(i)
                        if (child is Button) {
                            child.isSelected = false
                        }
                    }
                    // Select current button
                    isSelected = true
                }
            }
            gridLayout.addView(emojiButton)
        }
        
        // Select first emoji by default
        if (gridLayout.childCount > 0) {
            (gridLayout.getChildAt(0) as Button).isSelected = true
        }
    }
    
    /**
     * Gets the currently selected emoji from the grid
     */
    private fun getSelectedEmoji(gridLayout: GridLayout): String {
        for (i in 0 until gridLayout.childCount) {
            val child = gridLayout.getChildAt(i)
            if (child is Button && child.isSelected) {
                return child.text.toString()
            }
        }
        return MoodEmoji.HAPPY.emoji // Default fallback
    }
    
    /**
     * Shares a mood entry using implicit intent
     */
    private fun shareMoodEntry(moodEntry: MoodEntry) {
        val timeFormat = SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault())
        val formattedTime = timeFormat.format(Date(moodEntry.timestamp))
        
        val shareText = buildString {
            append("${moodEntry.emoji} Mood Entry\n")
            append("Date: $formattedTime\n")
            if (moodEntry.note.isNotEmpty()) {
                append("Note: ${moodEntry.note}\n")
            }
            append("\nShared from ThriveWell - Your Personal Wellness App")
        }
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share Mood Entry"))
    }
}