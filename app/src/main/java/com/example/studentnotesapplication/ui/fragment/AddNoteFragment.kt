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
import com.example.notesapp.databinding.FragmentAddNoteBinding
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.repository.TeacherRepository
import com.example.studentnotesapplication.ui.viewmodel.NoteViewModel
import com.example.studentnotesapplication.ui.adapter.TeacherSpinnerAdapter
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AddNoteFragment : Fragment() {
    
    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!
    
    private val noteViewModel: NoteViewModel by viewModels()
    private val args: AddNoteFragmentArgs by navArgs()
    
    @Inject
    lateinit var teacherRepository: TeacherRepository
    
    private var selectedTeacher: Teacher? = null
    private lateinit var teacherSpinnerAdapter: TeacherSpinnerAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNoteBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupTeacherSpinner()
        setupViews()
        observeViewModel()
        loadTeachers()
    }
    
    private fun setupViews() {
        binding.btnSaveNote.setOnClickListener {
            saveNote()
        }
        
        binding.btnCamera.setOnClickListener {
            // TODO: Implement camera functionality
            Toast.makeText(context, "Camera feature coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnGallery.setOnClickListener {
            // TODO: Implement gallery functionality
            Toast.makeText(context, "Gallery feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupTeacherSpinner() {
        teacherSpinnerAdapter = TeacherSpinnerAdapter(requireContext(), emptyList())
        binding.spinnerTeachers.adapter = teacherSpinnerAdapter
        
        binding.spinnerTeachers.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) { // Skip the first item if it's a placeholder
                    selectedTeacher = teacherSpinnerAdapter.getItem(position)
                }
            }
            
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                selectedTeacher = null
            }
        }
    }
    
    private fun loadTeachers() {
        lifecycleScope.launch {
            teacherRepository.getAllTeachers().collect { teachers ->
                println("AddNoteFragment: Loaded ${teachers.size} teachers from database")
                teachers.forEach { teacher ->
                    println("AddNoteFragment: Teacher: ${teacher.firstName} ${teacher.lastName} (${teacher.email})")
                }
                teacherSpinnerAdapter = TeacherSpinnerAdapter(requireContext(), teachers)
                binding.spinnerTeachers.adapter = teacherSpinnerAdapter
            }
        }
    }
    
    private fun saveNote() {
        val title = binding.etNoteTitle.text.toString().trim()
        val description = binding.etNoteDescription.text.toString().trim()
        
        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (selectedTeacher == null) {
            Toast.makeText(context, "Please select a teacher", Toast.LENGTH_SHORT).show()
            return
        }
        
        val note = Note(
            title = title,
            description = description,
            teacherId = selectedTeacher!!.id,
            studentId = args.studentId,
            imageUrls = emptyList() // TODO: Add image URLs when implemented
        )
        
        noteViewModel.addNote(note)
    }
    
    private fun observeViewModel() {
        noteViewModel.operationResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NoteViewModel.OperationResult.Success -> {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is NoteViewModel.OperationResult.Error -> {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        noteViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSaveNote.isEnabled = !isLoading
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
