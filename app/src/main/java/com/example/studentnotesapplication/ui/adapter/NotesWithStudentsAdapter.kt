package com.example.studentnotesapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.databinding.ItemNoteBinding
import com.example.studentnotesapplication.data.model.NoteWithStudent

import java.text.SimpleDateFormat
import java.util.*

class NotesWithStudentsAdapter(
    private val onNoteClick: (NoteWithStudent) -> Unit
) : ListAdapter<NoteWithStudent, NotesWithStudentsAdapter.NoteViewHolder>(NoteDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding, onNoteClick)
    }
    
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class NoteViewHolder(
        private val binding: ItemNoteBinding,
        private val onNoteClick: (NoteWithStudent) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(noteWithStudent: NoteWithStudent) {
            binding.apply {
                tvNoteTitle.text = noteWithStudent.note.title
                tvNoteDescription.text = noteWithStudent.note.description
                tvNoteMark.text = noteWithStudent.note.mark.toString()
                tvNoteDate.text = "Created: ${formatDate(noteWithStudent.note.createdAt)}"
                
                // Show student name instead of teacher name
                tvTeacherName.text = "Student: ${noteWithStudent.studentName}"
                
                root.setOnClickListener {
                    onNoteClick(noteWithStudent)
                }
            }
        }
        
        private fun formatDate(timestamp: Long): String {
            val date = Date(timestamp)
            val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            return formatter.format(date)
        }
    }
    
    private class NoteDiffCallback : DiffUtil.ItemCallback<NoteWithStudent>() {
        override fun areItemsTheSame(oldItem: NoteWithStudent, newItem: NoteWithStudent): Boolean {
            return oldItem.note.id == newItem.note.id
        }
        
        override fun areContentsTheSame(oldItem: NoteWithStudent, newItem: NoteWithStudent): Boolean {
            return oldItem == newItem
        }
    }
}
