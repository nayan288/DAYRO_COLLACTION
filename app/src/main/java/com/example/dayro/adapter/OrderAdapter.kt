package com.example.dayro.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dayro.R
import com.example.dayro.database.entity.Order
import com.example.dayro.database.entity.Product
import com.example.dayro.databinding.ItemOrderBinding

class OrderAdapter(
    private val products: Map<Int, Product>,
    private val isAdmin: Boolean = false,
    private val onUpdateStatusClick: ((Order) -> Unit)? = null
) : ListAdapter<Order, OrderAdapter.OrderViewHolder>(OrderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            val product = products[order.productId]
            
            if (isAdmin) {
                binding.orderCustomerName.visibility = View.VISIBLE
                binding.orderCustomerName.text = "Customer: ${order.userName}"
                binding.orderAddress.visibility = View.VISIBLE
                binding.orderAddress.text = "Address: ${order.userAddress}\nPhone: ${order.userPhone}"
                binding.btnUpdateStatus.visibility = View.VISIBLE
            } else {
                binding.orderCustomerName.visibility = View.GONE
                binding.orderAddress.visibility = View.GONE
                binding.btnUpdateStatus.visibility = View.GONE
            }

            binding.orderProductName.text = product?.name ?: "Unknown Product"
            binding.orderSize.text = "Size: ${order.size}"
            binding.orderQuantity.text = "Quantity: ${order.quantity}"
            binding.orderPrice.text = "Total: ₹${order.totalPrice}"
            binding.orderDate.text = "Date: ${order.orderDate}"
            binding.statusChip.text = order.status
            
            val statusColor = when (order.status) {
                "Pending" -> R.color.amber
                "Shipped" -> R.color.blue
                "Delivered" -> R.color.green
                "Cancelled" -> R.color.red
                else -> R.color.grey
            }
            binding.statusChip.setChipBackgroundColorResource(statusColor)

            binding.btnUpdateStatus.setOnClickListener { onUpdateStatusClick?.invoke(order) }
        }
    }

    class OrderDiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean = oldItem == newItem
    }
}
