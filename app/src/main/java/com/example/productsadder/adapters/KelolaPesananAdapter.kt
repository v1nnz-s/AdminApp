package com.example.productsadder.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.productsadder.models.Order
import com.example.productsadder.R
import com.example.productsadder.databinding.ItemOrderSummaryBinding
import com.example.productsadder.databinding.ItemPesananBinding
import com.example.productsadder.models.Pesanan
import java.text.SimpleDateFormat
import java.util.*

class KelolaPesananAdapter(
    private val onDelete: (String) -> Unit,
    private val onUpdateStatus: (String) -> Unit
) : RecyclerView.Adapter<KelolaPesananAdapter.PesananViewHolder>() {

    private val pesananList = mutableListOf<Order>()

    fun submitList(list: List<Order>) {
        pesananList.clear()
        pesananList.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PesananViewHolder {
        val binding = ItemPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PesananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PesananViewHolder, position: Int) {
        holder.bind(pesananList[position])
    }

    override fun getItemCount(): Int = pesananList.size

    inner class PesananViewHolder(private val binding: ItemPesananBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            binding.tvOrderId.text = "#${order.orderId}"
            binding.tvCustomerName.text = order.address.name
            binding.tvOrderDate.text = formatDate(order.date)
            binding.tvTotalAmount.text = formatPrice(order.totalPrice)
            binding.tvItemsCount.text = "${order.products.size} items"
            binding.tvStatus.text = order.orderStatus.capitalize()

            // Ubah background status sesuai status
            val statusBackground = when (order.orderStatus) {
                "pending" -> R.drawable.status_pending
                "completed" -> R.drawable.status_badge_active
                "cancelled" -> R.drawable.status_badge_inactive
                else -> R.drawable.status_pending
            }
            binding.tvStatus.setBackgroundResource(statusBackground)

            // Tombol
            binding.btnHapus.setOnClickListener {
                onDelete(order.firebaseId)
            }

            binding.btnUpdateStatus.setOnClickListener {
                onUpdateStatus(order.firebaseId)
            }



            // Sembunyikan tombol update kalau sudah completed
            if (order.orderStatus == "completed") {
                binding.btnUpdateStatus.visibility = View.GONE
            } else {
                binding.btnUpdateStatus.visibility = View.VISIBLE
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                val formatter = SimpleDateFormat("dd MMM yyyy", Locale("id"))
                val date = parser.parse(dateString)
                formatter.format(date!!)
            } catch (e: Exception) {
                dateString // fallback kalau format salah
            }
        }

        private fun formatPrice(price: Double): String {
            return "Rp %,d".format(price.toInt()).replace(',', '.')
        }
    }
}