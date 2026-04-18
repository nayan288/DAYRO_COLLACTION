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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayro.adapter.OrderAdapter
import com.example.dayro.database.entity.Order
import com.example.dayro.databinding.FragmentManageOrdersBinding
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.OrderViewModel
import com.example.dayro.viewmodel.ProductViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ManageOrdersFragment : Fragment() {
    private var _binding: FragmentManageOrdersBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManageOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    orderViewModel.allOrders,
                    productViewModel.allProducts
                ) { orders, allProducts ->
                    val productMap = allProducts.associateBy { it.id }
                    Pair(orders, productMap)
                }.collectLatest { (orders, productMap) ->
                    val adapter = OrderAdapter(
                        products = productMap,
                        isAdmin = true,
                        onUpdateStatusClick = { order -> showStatusDialog(order) }
                    )
                    
                    binding.manageOrdersRecyclerView.apply {
                        layoutManager = LinearLayoutManager(requireContext())
                        this.adapter = adapter
                    }
                    adapter.submitList(orders)
                }
            }
        }
    }

    private fun showStatusDialog(order: Order) {
        val statuses = arrayOf("Pending", "Shipped", "Delivered", "Cancelled")
        val currentStatusIndex = statuses.indexOf(order.status)

        AlertDialog.Builder(requireContext())
            .setTitle("Update Status for ${order.userName}")
            .setSingleChoiceItems(statuses, currentStatusIndex) { dialog, which ->
                val newStatus = statuses[which]
                orderViewModel.updateOrder(order.copy(status = newStatus))
                binding.root.snackbar("Status updated to $newStatus")
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
