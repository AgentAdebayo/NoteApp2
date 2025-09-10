package com.example.studentnotesapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import com.example.notesapp.R

import com.example.studentnotesapplication.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment() {
    
    private val authViewModel: AuthViewModel by viewModels()
    private var hasNavigated = false
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Check authentication status after a short delay
        CoroutineScope(Dispatchers.Main).launch {
            delay(2000) // Show splash for 2 seconds
            checkAuthStatus()
        }
    }
    
    private fun checkAuthStatus() {
        authViewModel.checkAuthStatus()
        authViewModel.authState.observe(viewLifecycleOwner) { authState ->
            if (hasNavigated) return@observe
            when (authState) {
                is AuthViewModel.AuthState.Success -> {
                    when (authState.userType) {
                        "student" -> {
                            findNavController().navigate(R.id.studentHomeFragment, null, NavOptions.Builder()
                                .setPopUpTo(R.id.splashFragment, true)
                                .build())
                            hasNavigated = true
                        }
                        "teacher" -> {
                            findNavController().navigate(R.id.teacherHomeFragment, null, NavOptions.Builder()
                                .setPopUpTo(R.id.splashFragment, true)
                                .build())
                            hasNavigated = true
                        }
                    }
                }
                is AuthViewModel.AuthState.LoggedOut -> {
                    findNavController().navigate(R.id.loginFragment, null, NavOptions.Builder()
                        .setPopUpTo(R.id.splashFragment, true)
                        .build())
                    hasNavigated = true
                }
                else -> {
                    // Handle error state
                    findNavController().navigate(R.id.loginFragment, null, NavOptions.Builder()
                        .setPopUpTo(R.id.splashFragment, true)
                        .build())
                    hasNavigated = true
                }
            }
        }
    }
}
