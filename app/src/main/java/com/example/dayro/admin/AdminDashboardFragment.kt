package com.example.dayro.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.dayro.R
import com.example.dayro.databinding.FragmentAdminDashboardBinding
import com.example.dayro.util.PreferenceManager

class AdminDashboardFragment : Fragment() {
    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardManageBrands.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_manageBrandsFragment)
        }

        binding.cardManageProducts.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_editDeleteProductFragment)
        }

        binding.cardManageOrders.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_manageOrdersFragment)
        }

        binding.cardManageUsers.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_manageUsersFragment)
        }

        binding.adminLogoutButton.setOnClickListener {
            PreferenceManager.clearSession(requireContext())
            findNavController().navigate(R.id.loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
