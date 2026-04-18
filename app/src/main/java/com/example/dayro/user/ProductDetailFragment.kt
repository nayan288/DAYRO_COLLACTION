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
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.dayro.R
import com.example.dayro.database.entity.Cart
import com.example.dayro.databinding.FragmentProductDetailBinding
import com.example.dayro.util.Constants
import com.example.dayro.util.PreferenceManager
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.CartViewModel
import com.example.dayro.viewmodel.ProductViewModel
import com.example.dayro.viewmodel.WishlistViewModel
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {
    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!
    private val args: ProductDetailFragmentArgs by navArgs()
    
    private val productViewModel: ProductViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()
    private val wishlistViewModel: WishlistViewModel by viewModels()

    private var selectedSize: String = "M"
    private var isWishlisted: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSizeChips()
        observeProduct()
        setupWishlist()
        setupAddToCart()
    }

    private fun setupSizeChips() {
        Constants.SIZES.forEach { size ->
            val chip = Chip(requireContext())
            chip.text = size
            chip.isCheckable = true
            if (size == "M") chip.isChecked = true
            chip.setOnClickListener { selectedSize = size }
            binding.sizeChipGroup.addView(chip)
        }
    }

    private fun observeProduct() {
        viewLifecycleOwner.lifecycleScope.launch {
            val product = productViewModel.getProductById(args.productId)
            product?.let {
                binding.productName.text = it.name
                binding.productPrice.text = "₹${it.price}"
                binding.productDescription.text = it.description
                Glide.with(this@ProductDetailFragment)
                    .load(it.imagePath)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.productImage)
            }
        }
    }

    private fun setupWishlist() {
        val userId = PreferenceManager.getUserId(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                wishlistViewModel.isInWishlist(userId, args.productId).collect {
                    isWishlisted = it
                    binding.wishlistButton.setImageResource(
                        if (it) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
                    )
                }
            }
        }

        binding.wishlistButton.setOnClickListener {
            wishlistViewModel.toggleWishlist(userId, args.productId, isWishlisted)
            binding.root.snackbar(if (isWishlisted) "Removed from Wishlist" else "Added to Wishlist")
        }
    }

    private fun setupAddToCart() {
        binding.addToCartButton.setOnClickListener {
            val userId = PreferenceManager.getUserId(requireContext())
            cartViewModel.addToCart(Cart(userId = userId, productId = args.productId, quantity = 1, size = selectedSize))
            binding.root.snackbar("Added to Cart (Size: $selectedSize)")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
