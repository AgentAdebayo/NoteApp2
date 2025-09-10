package com.example.studentnotesapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.notesapp.databinding.FragmentViewNoteBinding

import com.example.studentnotesapplication.ui.viewmodel.NoteViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ViewNoteFragment : Fragment() {
    
    private var _binding: FragmentViewNoteBinding? = null
    private val binding get() = _binding!!
    
    private val noteViewModel: NoteViewModel by viewModels()
    private val args: ViewNoteFragmentArgs by navArgs()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentViewNoteBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews()
        loadNote()
        observeViewModel()
    }
    
    private fun setupViews() {
        if (args.isTeacherView) {
            binding.llMarkUpdate.visibility = View.VISIBLE
            binding.btnUpdateMark.setOnClickListener {
                updateNoteMark()
            }
        } else {
            binding.llMarkUpdate.visibility = View.GONE
        }
    }
    
    private fun loadNote() {
        noteViewModel.getNoteById(args.noteId)
    }
    
    private fun updateNoteMark() {
        val markText = binding.etMark.text.toString().trim()
        
        if (markText.isEmpty()) {
            Toast.makeText(context, "Please enter a mark", Toast.LENGTH_SHORT).show()
            return
        }
        
        val mark = markText.toIntOrNull()
        if (mark == null || mark < 0 || mark > 100) {
            Toast.makeText(context, "Please enter a valid mark (0-100)", Toast.LENGTH_SHORT).show()
            return
        }
        
        noteViewModel.updateNoteMark(args.noteId, mark)
    }
    
    private fun observeViewModel() {
        noteViewModel.currentNote.observe(viewLifecycleOwner) { note ->
            note?.let {
                binding.tvNoteTitle.text = it.title
                binding.tvNoteDescription.text = it.description
                binding.tvNoteDate.text = "Created: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it.createdAt))}"
                binding.tvNoteMark.text = "Mark: ${it.mark}"
            }
        }
        
        noteViewModel.operationResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NoteViewModel.OperationResult.Success -> {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                    binding.etMark.text?.clear()
                }
                is NoteViewModel.OperationResult.Error -> {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        noteViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnUpdateMark.isEnabled = !isLoading
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
