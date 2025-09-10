package com.example.studentnotesapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.notesapp.databinding.ItemTeacherSelectionBinding
import com.example.studentnotesapplication.data.entity.Teacher

class TeacherSelectionAdapter(
    private val onTeacherSelected: (Teacher) -> Unit
) : ListAdapter<Teacher, TeacherSelectionAdapter.TeacherViewHolder>(TeacherDiffCallback()) {

    private var selectedTeacher: Teacher? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherViewHolder {
        val binding = ItemTeacherSelectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TeacherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeacherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TeacherViewHolder(
        private val binding: ItemTeacherSelectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(teacher: Teacher) {
            binding.tvTeacherName.text = "${teacher.firstName} ${teacher.lastName}"
            binding.tvTeacherEmail.text = teacher.email
            
            // Load avatar if available
            teacher.avatar?.let { avatarUrl ->
                Glide.with(binding.root.context)
                    .load(avatarUrl)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .into(binding.ivTeacherAvatar)
            } ?: run {
                binding.ivTeacherAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            }

            // Show selection indicator
            binding.ivSelected.visibility = if (selectedTeacher?.id == teacher.id) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }

            binding.root.setOnClickListener {
                selectedTeacher = teacher
                notifyDataSetChanged() // Refresh to show selection
                onTeacherSelected(teacher)
            }
        }
    }

    class TeacherDiffCallback : DiffUtil.ItemCallback<Teacher>() {
        override fun areItemsTheSame(oldItem: Teacher, newItem: Teacher): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Teacher, newItem: Teacher): Boolean {
            return oldItem == newItem
        }
    }
}
