package com.example.dayro.admin

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.dayro.database.entity.Brand
import com.example.dayro.databinding.FragmentAddEditBrandBinding
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.BrandViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddEditBrandFragment : Fragment() {
    private var _binding: FragmentAddEditBrandBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BrandViewModel by viewModels()
    private val args: AddEditBrandFragmentArgs by navArgs()

    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).circleCrop().into(binding.brandLogoPreview)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditBrandBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (args.brandId != -1) {
            setupEditMode()
        }

        binding.pickLogoButton.setOnClickListener { pickImage.launch("image/*") }

        binding.saveBrandButton.setOnClickListener { saveBrand() }
    }

    private fun setupEditMode() {
        viewLifecycleOwner.lifecycleScope.launch {
            val brand = viewModel.allBrands.first().find { it.id == args.brandId }
            brand?.let {
                binding.brandNameEditText.setText(it.brandName)
                binding.brandDescEditText.setText(it.brandDescription)
                if (it.brandLogoPath.isNotEmpty()) {
                    Glide.with(this@AddEditBrandFragment)
                        .load(it.brandLogoPath)
                        .circleCrop()
                        .into(binding.brandLogoPreview)
                }
            }
        }
    }

    private fun saveBrand() {
        val name = binding.brandNameEditText.text.toString()
        val desc = binding.brandDescEditText.text.toString()

        if (name.isEmpty()) {
            view?.snackbar("Brand name is required")
            return
        }

        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val brand = Brand(
            id = if (args.brandId == -1) 0 else args.brandId,
            brandName = name,
            brandDescription = desc,
            brandLogoPath = selectedImageUri?.toString() ?: "",
            createdDate = date
        )

        if (args.brandId == -1) {
            viewModel.addBrand(brand)
        } else {
            viewModel.updateBrand(brand)
        }

        view?.snackbar("Brand saved")
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
