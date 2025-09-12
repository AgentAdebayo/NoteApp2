package com.example.studentnotesapplication.ui.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.example.notesapp.databinding.FragmentAddNoteBinding
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.repository.TeacherRepository
import com.example.studentnotesapplication.ui.viewmodel.NoteViewModel
import com.example.studentnotesapplication.ui.adapter.TeacherSpinnerAdapter
import com.example.studentnotesapplication.ui.adapter.SelectedImagesAdapter
import com.example.studentnotesapplication.utils.PermissionHandler
import com.example.studentnotesapplication.utils.ImageUtils
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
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
    private lateinit var selectedImagesAdapter: SelectedImagesAdapter
    private val selectedImages = mutableListOf<String>()
    private var currentPhotoFile: File? = null
    
    // Activity result launchers
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            handleCameraResult()
        }
    }
    
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handleGalleryResult(uri)
            }
        }
    }
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val galleryGranted = permissions.values.any { it }
        
        if (cameraGranted) {
            openCamera()
        } else if (galleryGranted) {
            openGallery()
        } else {
            Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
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
        setupImagesRecyclerView()
        setupViews()
        observeViewModel()
        loadTeachers()
    }
    
    private fun setupViews() {
        binding.btnSaveNote.setOnClickListener {
            saveNote()
        }
        
        binding.btnCamera.setOnClickListener {
            checkCameraPermissionAndOpen()
        }
        
        binding.btnGallery.setOnClickListener {
            checkGalleryPermissionAndOpen()
        }
    }
    
    private fun setupImagesRecyclerView() {
        selectedImagesAdapter = SelectedImagesAdapter(
            onRemoveImage = { imagePath ->
                removeImage(imagePath)
            },
            isViewOnly = false
        )
        
        binding.rvSelectedImages.apply {
            layoutManager = GridLayoutManager(context, 3)
            adapter = selectedImagesAdapter
        }
        
        updateImagesVisibility()
    }
    
    private fun setupTeacherSpinner() {
        teacherSpinnerAdapter = TeacherSpinnerAdapter(requireContext(), emptyList())
        binding.spinnerTeachers.adapter = teacherSpinnerAdapter
        
        binding.spinnerTeachers.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTeacher = teacherSpinnerAdapter.getTeacherAtPosition(position)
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
            imageUrls = selectedImages.toList()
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
                null -> {
                    // Do nothing when result is null
                }
            }
        }
        
        noteViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSaveNote.isEnabled = !isLoading
        }
    }
    
    // Permission checking methods
    private fun checkCameraPermissionAndOpen() {
        if (PermissionHandler.isCameraPermissionGranted(requireContext())) {
            openCamera()
        } else {
            requestCameraPermission()
        }
    }
    
    private fun checkGalleryPermissionAndOpen() {
        if (PermissionHandler.isGalleryPermissionGranted(requireContext())) {
            openGallery()
        } else {
            requestGalleryPermission()
        }
    }
    
    private fun requestCameraPermission() {
        val permissions = arrayOf(Manifest.permission.CAMERA)
        permissionLauncher.launch(permissions)
    }
    
    private fun requestGalleryPermission() {
        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions)
    }
    
    // Camera and Gallery methods
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        currentPhotoFile = ImageUtils.createImageFile(requireContext())
        
        currentPhotoFile?.let { photoFile ->
            val photoURI = ImageUtils.getFileUri(requireContext(), photoFile)
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            cameraLauncher.launch(intent)
        }
    }
    
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }
    
    private fun handleCameraResult() {
        currentPhotoFile?.let { photoFile ->
            if (ImageUtils.isValidImageFile(photoFile.absolutePath)) {
                selectedImages.add(photoFile.absolutePath)
                selectedImagesAdapter.submitList(selectedImages.toList())
                updateImagesVisibility()
                Toast.makeText(context, "Photo added successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to capture photo", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun handleGalleryResult(uri: Uri) {
        try {
            val bitmap = ImageUtils.loadAndCompressImage(requireContext(), uri)
            bitmap?.let { compressedBitmap ->
                val imageFile = ImageUtils.createImageFile(requireContext())
                if (ImageUtils.saveBitmapToFile(compressedBitmap, imageFile)) {
                    selectedImages.add(imageFile.absolutePath)
                    selectedImagesAdapter.submitList(selectedImages.toList())
                    updateImagesVisibility()
                    Toast.makeText(context, "Image added successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
                }
            } ?: run {
                Toast.makeText(context, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error processing image", Toast.LENGTH_SHORT).show()
        }
    }
    
    // Image management methods
    private fun removeImage(imagePath: String) {
        selectedImages.remove(imagePath)
        selectedImagesAdapter.submitList(selectedImages.toList())
        updateImagesVisibility()
        
        // Delete the file from storage
        ImageUtils.deleteImageFile(imagePath)
    }
    
    private fun updateImagesVisibility() {
        if (selectedImages.isNotEmpty()) {
            binding.rvSelectedImages.visibility = View.VISIBLE
        } else {
            binding.rvSelectedImages.visibility = View.GONE
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
