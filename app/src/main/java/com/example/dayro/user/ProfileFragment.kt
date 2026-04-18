package com.example.dayro.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.dayro.R
import com.example.dayro.databinding.FragmentProfileBinding
import com.example.dayro.util.PreferenceManager

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = PreferenceManager.getUserName(requireContext()) ?: "User"
        val email = PreferenceManager.getUserEmail(requireContext()) ?: ""

        binding.profileName.text = name
        binding.profileEmail.text = email
        binding.profileInitials.text = name.firstOrNull()?.uppercase() ?: "U"

        binding.logoutButton.setOnClickListener {
            PreferenceManager.clearSession(requireContext())
            findNavController().navigate(R.id.loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
