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
import com.example.dayro.adapter.ProductAdapter
import com.example.dayro.databinding.FragmentWishlistBinding
import com.example.dayro.util.PreferenceManager
import com.example.dayro.viewmodel.ProductViewModel
import com.example.dayro.viewmodel.WishlistViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WishlistFragment : Fragment() {
    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!
    
    private val wishlistViewModel: WishlistViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = PreferenceManager.getUserId(requireContext())
        val adapter = ProductAdapter { product ->
            val action = WishlistFragmentDirections.actionWishlistFragmentToProductDetailFragment(product.id)
            findNavController().navigate(action)
        }

        binding.wishlistRecyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val allProducts = productViewModel.allProducts.first().associateBy { it.id }
                
                wishlistViewModel.getWishlistByUserId(userId).collect { wishlistItems ->
                    val wishlistedProducts = wishlistItems.mapNotNull { allProducts[it.productId] }
                    adapter.submitList(wishlistedProducts)
                    binding.emptyWishlistText.visibility = if (wishlistedProducts.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
