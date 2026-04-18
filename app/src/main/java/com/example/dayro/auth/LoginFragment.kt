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
import com.example.dayro.databinding.FragmentLoginBinding
import com.example.dayro.util.PreferenceManager
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (PreferenceManager.isLoggedIn(requireContext())) {
            if (PreferenceManager.isAdmin(requireContext())) {
                findNavController().navigate(R.id.action_loginFragment_to_adminDashboardFragment)
            } else {
                findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
            }
        }

        binding.loginButton.setOnClickListener {
            val email = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.login(email, password)
            } else {
                view.snackbar("Please fill all fields")
            }
        }

        binding.signUpTextView.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginStatus.collect { user ->
                    if (user != null) {
                        PreferenceManager.saveSession(
                            requireContext(),
                            user.id,
                            user.isAdmin,
                            user.name,
                            user.email
                        )
                        if (user.isAdmin) {
                            findNavController().navigate(R.id.action_loginFragment_to_adminDashboardFragment)
                        } else {
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                        }
                    } else {
                        view.snackbar("Invalid email or password")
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
