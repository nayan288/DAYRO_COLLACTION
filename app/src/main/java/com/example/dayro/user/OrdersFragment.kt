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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayro.adapter.OrderAdapter
import com.example.dayro.databinding.FragmentOrdersBinding
import com.example.dayro.util.PreferenceManager
import com.example.dayro.viewmodel.OrderViewModel
import com.example.dayro.viewmodel.ProductViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {
    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private val orderViewModel: OrderViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = PreferenceManager.getUserId(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Combine orders and products to ensure the adapter always has the necessary data
                combine(
                    orderViewModel.getOrdersByUserId(userId),
                    productViewModel.allProducts
                ) { orders, allProducts ->
                    val productMap = allProducts.associateBy { it.id }
                    Pair(orders, productMap)
                }.collectLatest { (orders, productMap) ->
                    val adapter = OrderAdapter(productMap)
                    binding.ordersRecyclerView.apply {
                        layoutManager = LinearLayoutManager(requireContext())
                        this.adapter = adapter
                    }
                    adapter.submitList(orders)
                    binding.emptyOrdersText.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
