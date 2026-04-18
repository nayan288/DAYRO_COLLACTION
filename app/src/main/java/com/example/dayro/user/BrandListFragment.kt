package com.example.dayro.user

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
import androidx.recyclerview.widget.GridLayoutManager
import com.example.dayro.adapter.BrandAdapter
import com.example.dayro.databinding.FragmentBrandListBinding
import com.example.dayro.viewmodel.BrandViewModel
import kotlinx.coroutines.launch

class BrandListFragment : Fragment() {
    private var _binding: FragmentBrandListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BrandViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrandListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BrandAdapter { brand ->
            val action = BrandListFragmentDirections.actionBrandListFragmentToBrandProductsFragment(brand.id)
            findNavController().navigate(action)
        }

        binding.brandRecyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allBrands.collect { brands ->
                    adapter.submitList(brands)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
