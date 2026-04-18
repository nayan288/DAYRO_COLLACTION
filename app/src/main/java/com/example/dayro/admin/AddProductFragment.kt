package com.example.dayro.admin

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.dayro.database.entity.Product
import com.example.dayro.databinding.FragmentAddProductBinding
import com.example.dayro.util.Constants
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.BrandViewModel
import com.example.dayro.viewmodel.ProductViewModel
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddProductFragment : Fragment() {
    private var _binding: FragmentAddProductBinding? = null
    private val binding get() = _binding!!
    private val productViewModel: ProductViewModel by viewModels()
    private val brandViewModel: BrandViewModel by viewModels()
    private val args: AddProductFragmentArgs by navArgs()

    private var selectedImageUri: Uri? = null
    private var selectedSize: String = "M"
    private var selectedBrandId: Int = 0

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).into(binding.productImagePreview)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        setupSizeChips()
        
        if (args.productId != -1) {
            setupEditMode()
        }

        binding.pickProductImageButton.setOnClickListener { pickImage.launch("image/*") }
        binding.saveProductButton.setOnClickListener { saveProduct() }
    }

    private fun setupDropdowns() {
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, Constants.CATEGORIES)
        binding.categoryDropdown.setAdapter(categoryAdapter)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                brandViewModel.allBrands.collect { brands ->
                    val brandNames = brands.map { it.brandName }
                    val brandAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, brandNames)
                    binding.brandDropdown.setAdapter(brandAdapter)
                    binding.brandDropdown.setOnItemClickListener { _, _, position, _ ->
                        selectedBrandId = brands[position].id
                    }
                }
            }
        }
    }

    private fun setupSizeChips() {
        Constants.SIZES.forEach { size ->
            val chip = Chip(requireContext())
            chip.text = size
            chip.isCheckable = true
            if (size == "M") chip.isChecked = true
            chip.setOnClickListener { selectedSize = size }
            binding.addProductSizeChipGroup.addView(chip)
        }
    }

    private fun setupEditMode() {
        viewLifecycleOwner.lifecycleScope.launch {
            val product = productViewModel.getProductById(args.productId)
            product?.let {
                binding.productNameEditText.setText(it.name)
                binding.productDescEditText.setText(it.description)
                binding.productPriceEditText.setText(it.price.toString())
                binding.productStockEditText.setText(it.stock.toString())
                binding.categoryDropdown.setText(it.category, false)
                selectedBrandId = it.brandId
                selectedSize = it.size
                if (it.imagePath.isNotEmpty()) {
                    Glide.with(this@AddProductFragment).load(it.imagePath).into(binding.productImagePreview)
                }
            }
        }
    }

    private fun saveProduct() {
        val name = binding.productNameEditText.text.toString()
        val desc = binding.productDescEditText.text.toString()
        val price = binding.productPriceEditText.text.toString().toDoubleOrNull() ?: 0.0
        val stock = binding.productStockEditText.text.toString().toIntOrNull() ?: 0
        val category = binding.categoryDropdown.text.toString()

        if (name.isEmpty() || category.isEmpty() || selectedBrandId == 0) {
            view?.snackbar("Please fill all required fields")
            return
        }

        val product = Product(
            id = if (args.productId == -1) 0 else args.productId,
            name = name,
            description = desc,
            price = price,
            stock = stock,
            category = category,
            brandId = selectedBrandId,
            size = selectedSize,
            imagePath = selectedImageUri?.toString() ?: ""
        )

        if (args.productId == -1) {
            productViewModel.addProduct(product)
        } else {
            productViewModel.updateProduct(product)
        }

        view?.snackbar("Product saved")
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
