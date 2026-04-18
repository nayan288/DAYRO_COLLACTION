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
import com.example.dayro.adapter.ProductAdapter
import com.example.dayro.databinding.FragmentEditDeleteProductBinding
import com.example.dayro.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

class EditDeleteProductFragment : Fragment() {
    private var _binding: FragmentEditDeleteProductBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditDeleteProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ProductAdapter { product ->
            val options = arrayOf("Edit", "Delete")
            AlertDialog.Builder(requireContext())
                .setTitle(product.name)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val action = EditDeleteProductFragmentDirections.actionEditDeleteProductFragmentToAddProductFragment(product.id)
                            findNavController().navigate(action)
                        }
                        1 -> {
                            viewModel.deleteProduct(product)
                        }
                    }
                }
                .show()
        }

        binding.editDeleteRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        binding.addProductFab.setOnClickListener {
            val action = EditDeleteProductFragmentDirections.actionEditDeleteProductFragmentToAddProductFragment(-1)
            findNavController().navigate(action)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allProducts.collect { products ->
                    adapter.submitList(products)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
