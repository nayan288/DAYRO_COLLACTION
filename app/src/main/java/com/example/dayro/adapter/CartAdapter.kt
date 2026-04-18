package com.example.dayro.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dayro.database.entity.Cart
import com.example.dayro.database.entity.Product
import com.example.dayro.databinding.ItemCartBinding

class CartAdapter(
    private val products: Map<Int, Product>,
    private val onQuantityChanged: (Cart, Int) -> Unit,
    private val onDeleteClick: (Cart) -> Unit
) : ListAdapter<Cart, CartAdapter.CartViewHolder>(CartDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cart: Cart) {
            val product = products[cart.productId]
            binding.productName.text = product?.name ?: "Unknown Product"
            binding.productPrice.text = "₹${(product?.price ?: 0.0) * cart.quantity}"
            binding.quantityText.text = cart.quantity.toString()

            Glide.with(binding.productImage.context)
                .load(product?.imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.productImage)

            binding.plusButton.setOnClickListener { onQuantityChanged(cart, cart.quantity + 1) }
            binding.minusButton.setOnClickListener {
                if (cart.quantity > 1) onQuantityChanged(cart, cart.quantity - 1)
            }
            binding.deleteButton.setOnClickListener { onDeleteClick(cart) }
        }
    }

    class CartDiffCallback : DiffUtil.ItemCallback<Cart>() {
        override fun areItemsTheSame(oldItem: Cart, newItem: Cart): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Cart, newItem: Cart): Boolean = oldItem == newItem
    }
}
