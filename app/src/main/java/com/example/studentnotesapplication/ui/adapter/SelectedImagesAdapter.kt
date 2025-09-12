package com.example.studentnotesapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.notesapp.databinding.ItemSelectedImageBinding
import java.io.File

class SelectedImagesAdapter(
    private val onRemoveImage: (String) -> Unit,
    private val isViewOnly: Boolean = false
) : ListAdapter<String, SelectedImagesAdapter.SelectedImageViewHolder>(SelectedImageDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SelectedImageViewHolder {
        val binding = ItemSelectedImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SelectedImageViewHolder(binding, onRemoveImage, isViewOnly)
    }
    
    override fun onBindViewHolder(holder: SelectedImageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class SelectedImageViewHolder(
        private val binding: ItemSelectedImageBinding,
        private val onRemoveImage: (String) -> Unit,
        private val isViewOnly: Boolean = false
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(imagePath: String) {
            binding.apply {
                // Load image using Glide
                Glide.with(ivSelectedImage.context)
                    .load(File(imagePath))
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(ivSelectedImage)
                
                // Show/hide remove button based on mode
                if (isViewOnly) {
                    btnRemoveImage.visibility = android.view.View.GONE
                } else {
                    btnRemoveImage.visibility = android.view.View.VISIBLE
                    // Set remove button click listener
                    btnRemoveImage.setOnClickListener {
                        onRemoveImage(imagePath)
                    }
                }
            }
        }
    }
    
    private class SelectedImageDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
        
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }
}
