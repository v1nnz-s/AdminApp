package com.example.productsadder.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionManager
import com.example.productsadder.R
import com.example.productsadder.adapters.OrderSummaryAdapter
import com.example.productsadder.models.LaporanPenjualanGrouped

class LaporanPenjualanAdapter(
    private val context: Context,
    private var laporanList: List<LaporanPenjualanGrouped>
) : RecyclerView.Adapter<LaporanPenjualanAdapter.LaporanViewHolder>() {

    inner class LaporanViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal: TextView = view.findViewById(R.id.tv_tanggal)
        val tvTotalPenjualan: TextView = view.findViewById(R.id.tv_total_penjualan)
        val tvJumlahPesanan: TextView = view.findViewById(R.id.tv_jumlah_pesanan)
        val tvRataRata: TextView = view.findViewById(R.id.tv_rata_rata)
        val rvDetailPesanan: RecyclerView = view.findViewById(R.id.rv_detail_orders)
        val layoutDetail: View = view.findViewById(R.id.layout_detail)
        val layoutExpandButton: View = view.findViewById(R.id.layout_expand_button)
        val ivExpandArrow: ImageView = view.findViewById(R.id.iv_expand_arrow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LaporanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_laporan_penjualan, parent, false)
        return LaporanViewHolder(view)
    }

    override fun onBindViewHolder(holder: LaporanViewHolder, position: Int) {
        val laporan = laporanList[position]

        val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(laporan.tanggal)

        holder.tvTanggal.text = dateStr
        holder.tvTotalPenjualan.text = "Rp ${"%,.0f".format(laporan.totalPendapatan)}"
        holder.tvJumlahPesanan.text = laporan.totalPesanan.toString()
        holder.tvRataRata.text = "Rp ${"%,.0f".format(laporan.rataRataPerPesanan)}"

        // Setup nested RecyclerView
        holder.rvDetailPesanan.layoutManager = LinearLayoutManager(context)
        holder.rvDetailPesanan.adapter = OrderSummaryAdapter(laporan.daftarOrder)

        // Expand/collapse logic
        TransitionManager.beginDelayedTransition(holder.itemView as ViewGroup)
        holder.layoutDetail.visibility = if (laporan.isExpanded) View.VISIBLE else View.GONE
        holder.ivExpandArrow.setImageResource(
            if (laporan.isExpanded) R.drawable.ic_arrow_up else R.drawable.ic_expand_more
        )

        holder.layoutExpandButton.setOnClickListener {
            laporan.isExpanded = !laporan.isExpanded
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = laporanList.size

    fun updateData(newList: List<LaporanPenjualanGrouped>) {
        laporanList = newList
        notifyDataSetChanged()
    }

    val currentData: List<LaporanPenjualanGrouped>
        get() = laporanList
}
