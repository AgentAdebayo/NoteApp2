package com.example.studentnotesapplication.ui.fragment.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesapp.R
import com.example.notesapp.databinding.FragmentTeacherHomeBinding

import com.example.studentnotesapplication.ui.adapter.NotesWithStudentsAdapter
import com.example.studentnotesapplication.ui.viewmodel.NoteViewModel
import com.example.studentnotesapplication.ui.viewmodel.AuthViewModel
import com.example.studentnotesapplication.data.preferences.UserPreferences
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TeacherHomeFragment : Fragment() {
    
    private var _binding: FragmentTeacherHomeBinding? = null
    private val binding get() = _binding!!
    
    private val noteViewModel: NoteViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var notesAdapter: NotesWithStudentsAdapter
    
    @Inject
    lateinit var userPreferences: UserPreferences
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupToolbar()
        observeViewModel()
        
        // Get teacher ID from user preferences
        lifecycleScope.launch {
            userPreferences.userId.collect { userId ->
                userId?.let { id ->
                    noteViewModel.loadNotesWithStudentsForTeacher(id)
                }
            }
        }
    }
    
    private fun setupRecyclerView() {
        notesAdapter = NotesWithStudentsAdapter { noteWithStudent ->
            // Navigate to view note with teacher view mode
            val action = TeacherHomeFragmentDirections.actionTeacherHomeFragmentToViewNoteFragment(
                noteId = noteWithStudent.note.id,
                isTeacherView = true
            )
            findNavController().navigate(action)
        }
        
        binding.rvNotes.apply {
            adapter = notesAdapter
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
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
        noteViewModel.notesWithStudents.observe(viewLifecycleOwner) { notesWithStudents ->
            if (notesWithStudents.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvNotes.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvNotes.visibility = View.VISIBLE
                notesAdapter.submitList(notesWithStudents)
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
