package com.example.studentnotesapplication.ui.fragment.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesapp.R
import com.example.notesapp.databinding.FragmentStudentHomeBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

import com.example.studentnotesapplication.ui.adapter.NotesWithTeachersAdapter
import com.example.studentnotesapplication.ui.viewmodel.NoteViewModel
import com.example.studentnotesapplication.ui.viewmodel.AuthViewModel
import com.example.studentnotesapplication.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StudentHomeFragment : Fragment() {
    
    private var _binding: FragmentStudentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val noteViewModel: NoteViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var notesAdapter: NotesWithTeachersAdapter
    
    @Inject
    lateinit var userPreferences: UserPreferences
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupViews()
        setupToolbar()
        observeViewModel()
        
        // Get student ID from user preferences
        lifecycleScope.launch {
            userPreferences.userId.collect { userId ->
                userId?.let { id ->
                    noteViewModel.loadNotesWithTeachersForStudent(id)
                }
            }
        }
    }
    
    private fun setupRecyclerView() {
        notesAdapter = NotesWithTeachersAdapter { noteWithTeacher ->
            // Navigate to view note
            val action = StudentHomeFragmentDirections.actionStudentHomeFragmentToViewNoteFragment(
                noteId = noteWithTeacher.note.id,
                isTeacherView = false
            )
            findNavController().navigate(action)
        }
        
        binding.rvNotes.apply {
            adapter = notesAdapter
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
        }
    }
    
    private fun setupViews() {
        binding.fabAddNote.setOnClickListener {
            lifecycleScope.launch {
                val studentId = userPreferences.userId.first()
                
                studentId?.let { id: Int ->
                    val action = StudentHomeFragmentDirections.actionStudentHomeFragmentToAddNoteFragment(
                        studentId = id,
                        teacherId = 0 // Will be selected by student in AddNoteFragment
                    )
                    findNavController().navigate(action)
                }
            }
        }
    }
    
    private fun setupToolbar() {
        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
            findNavController().navigate(R.id.loginFragment, null, NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build())
        }
    }
    
    private fun observeViewModel() {
        noteViewModel.notesWithTeachers.observe(viewLifecycleOwner) { notesWithTeachers ->
            if (notesWithTeachers.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvNotes.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvNotes.visibility = View.VISIBLE
                notesAdapter.submitList(notesWithTeachers)
            }
        }
        
        noteViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
