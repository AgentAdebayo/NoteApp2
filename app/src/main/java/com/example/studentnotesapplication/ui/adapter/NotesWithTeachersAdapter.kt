package com.example.studentnotesapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.databinding.ItemNoteBinding
import com.example.studentnotesapplication.data.model.NoteWithTeacher

import java.text.SimpleDateFormat
import java.util.*

class NotesWithTeachersAdapter(
    private val onNoteClick: (NoteWithTeacher) -> Unit
) : ListAdapter<NoteWithTeacher, NotesWithTeachersAdapter.NoteViewHolder>(NoteDiffCallback()) {
    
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
        private val onNoteClick: (NoteWithTeacher) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(noteWithTeacher: NoteWithTeacher) {
            binding.apply {
                tvNoteTitle.text = noteWithTeacher.note.title
                tvNoteDescription.text = noteWithTeacher.note.description
                tvNoteMark.text = noteWithTeacher.note.mark.toString()
                tvNoteDate.text = "Created: ${formatDate(noteWithTeacher.note.createdAt)}"
                
                // Show teacher name instead of hardcoded "John Doe"
                tvTeacherName.text = "Teacher: ${noteWithTeacher.teacherName}"
                
                root.setOnClickListener {
                    onNoteClick(noteWithTeacher)
                }
            }
        }
        
        private fun formatDate(timestamp: Long): String {
            val date = Date(timestamp)
            val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            return formatter.format(date)
        }
    }
    
    private class NoteDiffCallback : DiffUtil.ItemCallback<NoteWithTeacher>() {
        override fun areItemsTheSame(oldItem: NoteWithTeacher, newItem: NoteWithTeacher): Boolean {
            return oldItem.note.id == newItem.note.id
        }
        
        override fun areContentsTheSame(oldItem: NoteWithTeacher, newItem: NoteWithTeacher): Boolean {
            return oldItem == newItem
        }
    }
}
