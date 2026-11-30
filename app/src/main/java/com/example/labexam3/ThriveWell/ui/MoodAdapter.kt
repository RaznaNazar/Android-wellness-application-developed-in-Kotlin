package com.example.labexam3.ThriveWell.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam3.ThriveWell.model.MoodEntry
import com.example.labexam3.R
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter for displaying mood entries in RecyclerView
 */
class MoodAdapter(
    private val onMoodShare: (MoodEntry) -> Unit
) : ListAdapter<MoodEntry, MoodAdapter.MoodViewHolder>(MoodDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        
        private val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        private val moodTime: TextView = itemView.findViewById(R.id.mood_time)
        private val moodNote: TextView = itemView.findViewById(R.id.mood_note)
        private val moodShare: ImageButton = itemView.findViewById(R.id.mood_share)

        fun bind(moodEntry: MoodEntry) {
            moodEmoji.text = moodEntry.emoji
            
            // Format timestamp
            val timeFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
            val formattedTime = timeFormat.format(Date(moodEntry.timestamp))
            moodTime.text = formattedTime
            
            // Set note text or hide if empty
            if (moodEntry.note.isNotEmpty()) {
                moodNote.text = moodEntry.note
                moodNote.visibility = View.VISIBLE
            } else {
                moodNote.visibility = View.GONE
            }
            
            // Set share click listener
            moodShare.setOnClickListener {
                onMoodShare(moodEntry)
            }
        }
    }

    /**
     * DiffUtil callback for efficient list updates
     */
    class MoodDiffCallback : DiffUtil.ItemCallback<MoodEntry>() {
        override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem == newItem
        }
    }
}