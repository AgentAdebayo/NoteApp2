package com.example.studentnotesapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.notesapp.databinding.ItemTeacherBinding
import com.example.studentnotesapplication.data.entity.Teacher


class TeachersAdapter : ListAdapter<Teacher, TeachersAdapter.TeacherViewHolder>(TeacherDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherViewHolder {
        val binding = ItemTeacherBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TeacherViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: TeacherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class TeacherViewHolder(
        private val binding: ItemTeacherBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(teacher: Teacher) {
            binding.apply {
                tvTeacherName.text = "${teacher.firstName} ${teacher.lastName}"
                tvTeacherEmail.text = teacher.email
                
                // Load teacher avatar using Glide if available
                teacher.avatar?.let { avatarUrl ->
                    Glide.with(ivTeacherAvatar.context)
                        .load(avatarUrl)
                        .placeholder(android.R.drawable.ic_menu_myplaces)
                        .error(android.R.drawable.ic_menu_myplaces)
                        .circleCrop()
                        .into(ivTeacherAvatar)
                } ?: run {
                    // Set default avatar if no avatar URL
                    ivTeacherAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
                }
            }
        }
    }
    
    private class TeacherDiffCallback : DiffUtil.ItemCallback<Teacher>() {
        override fun areItemsTheSame(oldItem: Teacher, newItem: Teacher): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Teacher, newItem: Teacher): Boolean {
            return oldItem == newItem
        }
    }
}
