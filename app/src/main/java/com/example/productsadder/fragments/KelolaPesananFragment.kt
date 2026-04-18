package com.example.productsadder.fragments

import android.os.Bundle
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.productsadder.models.Order
import com.example.productsadder.adapters.KelolaPesananAdapter
import com.example.productsadder.databinding.FragmentKelolaPesananBinding
import com.google.firebase.firestore.FirebaseFirestore

class KelolaPesananFragment : Fragment() {

    private var _binding: FragmentKelolaPesananBinding? = null
    private val binding get() = _binding!!

    private lateinit var pesananAdapter: KelolaPesananAdapter
    private val db = FirebaseFirestore.getInstance()
    private val allOrders = mutableListOf<Order>()
    private var statusFilter = mutableListOf("Semua")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKelolaPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRecyclerView()
        fetchOrders()

        binding.swipeRefresh.setOnRefreshListener {
            fetchOrders()
        }
    }

    private fun setupRecyclerView() {
        pesananAdapter = KelolaPesananAdapter(
            onDelete = { orderId -> deleteOrder(orderId) },
            onUpdateStatus = { orderId -> updateOrderStatus(orderId) }
        )
        binding.rvPesanan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pesananAdapter
        }
    }

    private fun fetchOrders() {
        binding.swipeRefresh.isRefreshing = true
        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->
                val orders = result.mapNotNull { doc ->
                    val order = doc.toObject(Order::class.java)
                    order?.apply {
                        firebaseId = doc.id
                    }
                }

                allOrders.clear()
                allOrders.addAll(orders)

                // Ambil semua status unik
                val uniqueStatuses = allOrders.mapNotNull { it.orderStatus }.distinct().sorted()
                statusFilter = mutableListOf("Semua")
                statusFilter.addAll(uniqueStatuses)

                // Update Spinner
                val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusFilter)
                binding.spinnerStatus.adapter = spinnerAdapter

                binding.spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        filterByStatus(statusFilter[position])
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

                filterByStatus(statusFilter.first())
                binding.swipeRefresh.isRefreshing = false
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                binding.swipeRefresh.isRefreshing = false
            }
    }


    private fun filterByStatus(status: String) {
        val filtered = if (status == "Semua") {
            allOrders
        } else {
            allOrders.filter {
                it.orderStatus.trim().equals(status.trim(), ignoreCase = true)
            }
        }

        pesananAdapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }



    private fun deleteOrder(documentId: String) {
        db.collection("orders").document(documentId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Pesanan dihapus", Toast.LENGTH_SHORT).show()
                fetchOrders()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal menghapus pesanan", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateOrderStatus(documentId: String) {
        db.collection("orders").document(documentId)
            .update("orderStatus", "completed")
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Status diperbarui", Toast.LENGTH_SHORT).show()
                fetchOrders()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
