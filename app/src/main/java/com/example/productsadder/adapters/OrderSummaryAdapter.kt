package com.example.productsadder.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.productsadder.R
import com.example.productsadder.models.Order

class OrderSummaryAdapter(
    private val orderList: List<Order>
) : RecyclerView.Adapter<OrderSummaryAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tv_order_id)
        val tvOrderAmount: TextView = itemView.findViewById(R.id.tv_order_amount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_summary, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orderList[position]
        holder.tvOrderId.text = "Order #${order.orderId}"
        holder.tvOrderAmount.text = "Rp ${order.totalPrice.toInt()}"
    }

    override fun getItemCount(): Int = orderList.size
}
