package com.example.dayro.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dayro.database.entity.Brand
import com.example.dayro.databinding.ItemBrandBinding

class BrandAdapter(private val onItemClick: (Brand) -> Unit) :
    ListAdapter<Brand, BrandAdapter.BrandViewHolder>(BrandDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        val binding = ItemBrandBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BrandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BrandViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BrandViewHolder(private val binding: ItemBrandBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(brand: Brand) {
            binding.brandName.text = brand.brandName
            
            Glide.with(binding.brandLogo.context)
                .load(brand.brandLogoPath)
                .circleCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.brandLogo)

            binding.root.setOnClickListener { onItemClick(brand) }
        }
    }

    class BrandDiffCallback : DiffUtil.ItemCallback<Brand>() {
        override fun areItemsTheSame(oldItem: Brand, newItem: Brand): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Brand, newItem: Brand): Boolean = oldItem == newItem
    }
}
