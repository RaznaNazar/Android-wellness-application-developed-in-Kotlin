package com.example.labexam3.ThriveWell.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam3.R
import com.example.labexam3.ThriveWell.model.Habit
import com.google.android.material.checkbox.MaterialCheckBox

/**
 * Adapter for displaying habits in RecyclerView
 */
class HabitsAdapter(
    private val onHabitToggle: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : ListAdapter<HabitsFragment.HabitItem, HabitsAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        
        private val habitName: TextView = itemView.findViewById(R.id.habit_name)
        private val habitDescription: TextView = itemView.findViewById(R.id.habit_description)
        private val habitCheckbox: MaterialCheckBox = itemView.findViewById(R.id.habit_checkbox)
        private val habitMenu: ImageButton = itemView.findViewById(R.id.habit_menu)

        fun bind(item: HabitsFragment.HabitItem) {
            val habit = item.habit
            
            habitName.text = habit.name
            habitDescription.text = habit.description
            habitCheckbox.isChecked = item.isCompleted
            
            // Set checkbox click listener
            habitCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked != item.isCompleted) {
                    onHabitToggle(habit)
                }
            }
            
            // Set menu click listener
            habitMenu.setOnClickListener {
                showHabitMenu(habit)
            }
        }
        
        /**
         * Shows context menu for habit options
         */
        private fun showHabitMenu(habit: Habit) {
            val popupMenu = PopupMenu(itemView.context, habitMenu)
            popupMenu.menuInflater.inflate(R.menu.habit_menu, popupMenu.menu)
            
            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onHabitEdit(habit)
                        true
                    }
                    R.id.action_delete -> {
                        onHabitDelete(habit)
                        true
                    }
                    else -> false
                }
            }
            
            popupMenu.show()
        }
    }

    /**
     * DiffUtil callback for efficient list updates
     */
    class HabitDiffCallback : DiffUtil.ItemCallback<HabitsFragment.HabitItem>() {
        override fun areItemsTheSame(
            oldItem: HabitsFragment.HabitItem,
            newItem: HabitsFragment.HabitItem
        ): Boolean {
            return oldItem.habit.id == newItem.habit.id
        }

        override fun areContentsTheSame(
            oldItem: HabitsFragment.HabitItem,
            newItem: HabitsFragment.HabitItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}