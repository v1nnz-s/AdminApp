package com.example.productsadder

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.productsadder.databinding.FragmentAdminHomeBinding
import com.example.productsadder.viewmodel.AdminHomeViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class AdminHomeFragment : Fragment() {

    private val viewModel: AdminHomeViewModel by viewModels()
    private lateinit var barChart: BarChart
    private lateinit var jumlahPesananText: TextView
    private lateinit var jumlahProdukText: TextView
    private lateinit var jumlahUserText: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_admin_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi TextView dan BarChart
        jumlahPesananText = view.findViewById(R.id.textJumlahPesanan)
        jumlahProdukText = view.findViewById(R.id.textJumlahProdukTerjual)
        jumlahUserText = view.findViewById(R.id.textJumlahUser)
        barChart = view.findViewById(R.id.barChart)

        // Navigasi antar fragment
        view.findViewById<CardView>(R.id.cardLaporan).setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_laporanPenjualanFragment)
        }
        view.findViewById<CardView>(R.id.cardTambahProduk).setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_addProductFragment)
        }
        view.findViewById<CardView>(R.id.cardKelolaPesanan).setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_manageOrdersFragment)
        }
        view.findViewById<CardView>(R.id.cardKelolaUser).setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_manageUsersFragment)
        }

        // Observasi statistik harian
        lifecycleScope.launchWhenStarted {
            viewModel.statistik.collect { statistik ->
                jumlahPesananText.text = statistik.jumlahPesanan.toString()
                jumlahProdukText.text = statistik.jumlahProduk.toString()
                jumlahUserText.text = statistik.jumlahUser.toString()
            }
        }

        // Observasi data chart
        lifecycleScope.launchWhenStarted {
            viewModel.dataChart.collect { data ->
                setupBarChart(data)
            }
        }

        viewModel.fetchStatistikHariIni()
        viewModel.fetchProdukTerjualMingguan()
    }

    // Fungsi untuk setup chart dengan data dari Firebase
    private fun setupBarChart(data: Map<String, Int>) {
        val labels = data.keys.toList()
        val entries = labels.mapIndexed { index, label ->
            BarEntry(index.toFloat(), data[label]?.toFloat() ?: 0f)
        }

        val dataSet = BarDataSet(entries, "Produk Terjual per Hari")
        dataSet.color = ContextCompat.getColor(requireContext(), R.color.primary_color)
        val barData = BarData(dataSet)

        barChart.data = barData
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        barChart.xAxis.granularity = 1f
        barChart.xAxis.setDrawGridLines(false)

        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false

        barChart.description.isEnabled = false
        barChart.invalidate()
    }
}
