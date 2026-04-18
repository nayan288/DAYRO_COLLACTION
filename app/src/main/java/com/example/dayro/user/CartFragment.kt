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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayro.R
import com.example.dayro.adapter.CartAdapter
import com.example.dayro.database.entity.Order
import com.example.dayro.databinding.FragmentCartBinding
import com.example.dayro.util.PreferenceManager
import com.example.dayro.util.snackbar
import com.example.dayro.viewmodel.CartViewModel
import com.example.dayro.viewmodel.OrderViewModel
import com.example.dayro.viewmodel.ProductViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CartFragment : Fragment() {
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    
    private val cartViewModel: CartViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = PreferenceManager.getUserId(requireContext())
        
        binding.shippingName.setText(PreferenceManager.getUserName(requireContext()))

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    cartViewModel.getCartByUserId(userId),
                    productViewModel.allProducts
                ) { cartItems, allProducts ->
                    val productMap = allProducts.associateBy { it.id }
                    Pair(cartItems, productMap)
                }.collectLatest { (cartItems, productMap) ->
                    val adapter = CartAdapter(
                        products = productMap,
                        onQuantityChanged = { cart, qty -> cartViewModel.updateCart(cart.copy(quantity = qty)) },
                        onDeleteClick = { cart -> cartViewModel.removeFromCart(cart) }
                    )

                    binding.cartRecyclerView.apply {
                        layoutManager = LinearLayoutManager(requireContext())
                        this.adapter = adapter
                    }
                    adapter.submitList(cartItems)
                    
                    if (cartItems.isEmpty()) {
                        binding.emptyCartText.visibility = View.VISIBLE
                        binding.checkoutCard.visibility = View.GONE
                    } else {
                        binding.emptyCartText.visibility = View.GONE
                        binding.checkoutCard.visibility = View.VISIBLE
                        
                        var total = 0.0
                        cartItems.forEach { cart ->
                            val product = productMap[cart.productId]
                            total += (product?.price ?: 0.0) * cart.quantity
                        }
                        binding.totalPriceText.text = "Total: ₹$total"
                    }
                }
            }
        }

        binding.placeOrderButton.setOnClickListener {
            val name = binding.shippingName.text.toString()
            val phone = binding.shippingPhone.text.toString()
            val address = binding.shippingAddress.text.toString()
            val email = PreferenceManager.getUserEmail(requireContext()) ?: ""
            
            if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                binding.root.snackbar("Please enter name, phone and address")
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val allProducts = productViewModel.allProducts.first().associateBy { it.id }
                val cartItems = cartViewModel.getCartByUserId(userId).first()
                val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                if (cartItems.isNotEmpty()) {
                    cartItems.forEach { cart ->
                        val product = allProducts[cart.productId]
                        val order = Order(
                            userId = userId,
                            productId = cart.productId,
                            quantity = cart.quantity,
                            totalPrice = (product?.price ?: 0.0) * cart.quantity,
                            orderDate = date,
                            size = cart.size, // Size added from cart
                            userName = name,
                            userEmail = email,
                            userPhone = phone,
                            userAddress = address
                        )
                        orderViewModel.placeOrder(order)
                    }
                    
                    cartViewModel.clearCart(userId)
                    binding.root.snackbar("Order placed successfully!")
                    findNavController().navigate(R.id.ordersFragment)
                } else {
                    binding.root.snackbar("Your cart is empty")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
