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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayro.R
import com.example.dayro.adapter.BrandAdapter
import com.example.dayro.adapter.ProductAdapter
import com.example.dayro.databinding.FragmentHomeBinding
import com.example.dayro.util.Constants
import com.example.dayro.viewmodel.BrandViewModel
import com.example.dayro.viewmodel.ProductViewModel
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val productViewModel: ProductViewModel by viewModels()
    private val brandViewModel: BrandViewModel by viewModels()

    private lateinit var productAdapter: ProductAdapter
    private lateinit var brandAdapter: BrandAdapter
    private lateinit var searchAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupChips()
        setupSearch()
        observeData()
    }

    private fun setupRecyclerViews() {
        productAdapter = ProductAdapter { product ->
            val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(product.id)
            findNavController().navigate(action)
        }
        binding.productRecyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }

        brandAdapter = BrandAdapter { brand ->
            val action = HomeFragmentDirections.actionHomeFragmentToBrandProductsFragment(brand.id)
            findNavController().navigate(action)
        }
        binding.brandRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = brandAdapter
        }

        searchAdapter = ProductAdapter { product ->
            val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(product.id)
            findNavController().navigate(action)
        }
        binding.searchResultRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private fun setupChips() {
        Constants.CATEGORIES.forEach { category ->
            val chip = Chip(requireContext())
            chip.text = category
            chip.isCheckable = true
            chip.setOnClickListener {
                if (chip.isChecked) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        productViewModel.getProductsByCategory(category).collect {
                            productAdapter.submitList(it)
                        }
                    }
                } else {
                    productAdapter.submitList(productViewModel.allProducts.value)
                }
            }
            binding.categoryChipGroup.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.searchView.editText.setOnEditorActionListener { _, _, _ ->
            val query = binding.searchView.text.toString()
            productViewModel.setSearchQuery(query)
            false
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    productViewModel.allProducts.collect { products ->
                        productAdapter.submitList(products)
                    }
                }
                launch {
                    brandViewModel.allBrands.collect { brands ->
                        brandAdapter.submitList(brands)
                    }
                }
                launch {
                    productViewModel.searchResults.collect { results ->
                        searchAdapter.submitList(results)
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
