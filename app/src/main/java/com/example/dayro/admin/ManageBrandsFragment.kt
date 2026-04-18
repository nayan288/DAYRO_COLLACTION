package com.example.dayro.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayro.R
import com.example.dayro.adapter.BrandAdapter
import com.example.dayro.databinding.FragmentManageBrandsBinding
import com.example.dayro.viewmodel.BrandViewModel
import kotlinx.coroutines.launch

class ManageBrandsFragment : Fragment() {
    private var _binding: FragmentManageBrandsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BrandViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManageBrandsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BrandAdapter { brand ->
            val options = arrayOf("Edit", "Delete")
            AlertDialog.Builder(requireContext())
                .setTitle(brand.brandName)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val action = ManageBrandsFragmentDirections.actionManageBrandsFragmentToAddEditBrandFragment(brand.id)
                            findNavController().navigate(action)
                        }
                        1 -> {
                            confirmDelete(brand)
                        }
                    }
                }
                .show()
        }

        binding.manageBrandsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        binding.addBrandFab.setOnClickListener {
            findNavController().navigate(R.id.action_manageBrandsFragment_to_addEditBrandFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allBrands.collect { brands ->
                    adapter.submitList(brands)
                }
            }
        }
    }

    private fun confirmDelete(brand: com.example.dayro.database.entity.Brand) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Brand")
            .setMessage("Are you sure you want to delete ${brand.brandName}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteBrand(brand)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
