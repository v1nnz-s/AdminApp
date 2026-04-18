package com.example.productsadder.models

import java.util.*

data class LaporanPenjualanGrouped(
    val tanggal: Date,
    val totalPendapatan: Double,
    val totalPesanan: Int,
    val rataRataPerPesanan: Double,
    val daftarOrder: List<Order>,
    var isExpanded: Boolean = false
)
