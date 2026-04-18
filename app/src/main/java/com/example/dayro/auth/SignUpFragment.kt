package com.example.dayro.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dayro.R
import com.example.dayro.database.entity.User
import com.example.dayro.databinding.FragmentSignUpBinding
import com.example.dayro.util.PreferenceManager
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.signUpButton.setOnClickListener {
            val name = binding.nameEditText.text.toString()
            val email = binding.emailEditText.text.toString()
            val phone = binding.phoneEditText.text.toString()
            val password = binding.passwordEditText.text.toString()

            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                val user = User(name = name, email = email, password = password, phone = phone, isAdmin = false)
                viewModel.signUp(user)
            } else {
                view.snackbar("Please fill all required fields")
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.registrationStatus.collect { userId ->
                    if (userId > 0) {
                        PreferenceManager.saveSession(
                            requireContext(),
                            userId.toInt(),
                            false,
                            binding.nameEditText.text.toString(),
                            binding.emailEditText.text.toString()
                        )
                        findNavController().navigate(R.id.action_signUpFragment_to_homeFragment)
                    } else {
                        view.snackbar("Registration failed")
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
