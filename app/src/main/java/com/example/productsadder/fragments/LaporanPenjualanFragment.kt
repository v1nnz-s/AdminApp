package com.example.productsadder.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.productsadder.adapter.LaporanPenjualanAdapter
import com.example.productsadder.databinding.FragmentLaporanPenjualanBinding
import com.example.productsadder.models.LaporanPenjualanGrouped
import com.example.productsadder.models.Order
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import android.graphics.pdf.PdfDocument
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Environment
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream


class LaporanPenjualanFragment : Fragment() {

    private var selectedDate: Date? = null

    private var _binding: FragmentLaporanPenjualanBinding? = null
    private val binding get() = _binding!!

    private lateinit var laporanAdapter: LaporanPenjualanAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaporanPenjualanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        laporanAdapter = LaporanPenjualanAdapter(requireContext(), emptyList())
        binding.rvLaporanPenjualan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLaporanPenjualan.adapter = laporanAdapter

        binding.btnFilterDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnResetFilter.setOnClickListener {
            selectedDate = null
            binding.btnFilterDate.text = "Pilih Tanggal"
            loadData()
        }

        binding.btnExportPdf.setOnClickListener {

            if (laporanAdapter.currentData.isNotEmpty()) {
                exportToPdf(laporanAdapter.currentData)
            } else {
                Toast.makeText(requireContext(), "Tidak ada data untuk diekspor", Toast.LENGTH_SHORT).show()
            }
        }


        loadData()
    }


    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth, 0, 0, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                selectedDate = calendar.time
                binding.btnFilterDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(selectedDate!!)
                loadData()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun exportToPdf(laporan: List<LaporanPenjualanGrouped>) {
        val document = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint().apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        var y = 40
        canvas.drawText("Laporan Penjualan", 220f, y.toFloat(), titlePaint)
        y += 30

        laporan.forEach {
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it.tanggal)
            canvas.drawText("Tanggal: $dateStr", 20f, y.toFloat(), paint)
            y += 20
            canvas.drawText("Total Pendapatan: Rp ${it.totalPendapatan}", 20f, y.toFloat(), paint)
            y += 20
            canvas.drawText("Total Pesanan: ${it.totalPesanan}", 20f, y.toFloat(), paint)
            y += 20
            canvas.drawText("Rata-rata per pesanan: Rp ${"%.0f".format(it.rataRataPerPesanan)}", 20f, y.toFloat(), paint)
            y += 30

            // Halaman penuh? Buat halaman baru
            if (y > 800) {
                document.finishPage(page)
                val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, document.pages.size + 1).create()
                val newPage = document.startPage(newPageInfo)
                val newCanvas = newPage.canvas
                y = 40

                // Gambar judul ulang kalau perlu
                newCanvas.drawText("Laporan Penjualan (Lanjutan)", 220f, y.toFloat(), titlePaint)
                y += 30

                // Set canvas ke newCanvas
                canvas.apply {
                    drawText("...", 20f, y.toFloat(), paint)
                    // lanjutkan menggambar di canvas baru
                }

                // Tapi perlu refactor agar `canvas` yang dipakai adalah `newCanvas`
            }
        }

        document.finishPage(page)

        val fileName = "LaporanPenjualan_${System.currentTimeMillis()}.pdf"
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val filePath = File(downloadsDir, fileName)
        document.writeTo(FileOutputStream(filePath))
        document.close()

        Toast.makeText(requireContext(), "PDF berhasil disimpan: ${filePath.absolutePath}", Toast.LENGTH_LONG).show()
    }

    private fun Double.toRupiah(): String {
        return "Rp %,d".format(this.toInt())
    }

    private fun loadData() {
        db.collection("orders")
            .whereEqualTo("orderStatus", "completed")
            .get()
            .addOnSuccessListener { result ->
                val orders = result.documents.mapNotNull { it.toObject(Order::class.java) }

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                val filteredOrders = selectedDate?.let { selected ->
                    val target = sdf.format(selected)
                    orders.filter { it.date == target }
                } ?: orders

                val groupedMap = filteredOrders.groupBy { it.date }

                val groupedList = groupedMap.map { (dateStr, ordersPerDate) ->
                    val parsedDate = sdf.parse(dateStr) ?: Date()
                    val total = ordersPerDate.sumOf { it.totalPrice }
                    val avg = if (ordersPerDate.isNotEmpty()) total / ordersPerDate.size else 0.0

                    LaporanPenjualanGrouped(
                        tanggal = parsedDate,
                        totalPendapatan = total,
                        totalPesanan = ordersPerDate.size,
                        rataRataPerPesanan = avg,
                        daftarOrder = ordersPerDate
                    )
                }

                // 🔢 Hitung total pendapatan dan pesanan keseluruhan
                val totalPendapatanAll = groupedList.sumOf { it.totalPendapatan }
                val totalPesananAll = groupedList.sumOf { it.totalPesanan }

                // ✅ Tampilkan ke TextView
                binding.tvTotalPendapatan.text = totalPendapatanAll.toRupiah()
                binding.tvTotalOrders.text = totalPesananAll.toString()

                laporanAdapter.updateData(groupedList)

                if (groupedList.isEmpty()) {
                    binding.rvLaporanPenjualan.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvLaporanPenjualan.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                }
            }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
