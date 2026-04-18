package com.example.productsadder.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import com.example.productsadder.BaseAdminFragment
import com.example.productsadder.R
import java.util.*

class TambahProdukFragment : BaseAdminFragment() {

    private lateinit var etNamaProduk: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var etHarga: EditText
    private lateinit var etStok: EditText
    private lateinit var spinnerKategori: Spinner
    private lateinit var ivPreviewGambar: ImageView
    private lateinit var btnPilihGambar: Button
    private lateinit var btnSimpanProduk: Button

    private var selectedImageUri: Uri? = null
    private val kategoriList = listOf("Mesin", "Elektronik", "Fashion", "Makanan", "Kesehatan", "Olahraga", "Lainnya")

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            ivPreviewGambar.setImageURI(selectedImageUri)
            ivPreviewGambar.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tambah_produk, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupSpinner()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        etNamaProduk = view.findViewById(R.id.et_nama_produk)
        etDeskripsi = view.findViewById(R.id.et_deskripsi)
        etHarga = view.findViewById(R.id.et_harga)
        etStok = view.findViewById(R.id.et_stok)
        spinnerKategori = view.findViewById(R.id.spinner_kategori)
        ivPreviewGambar = view.findViewById(R.id.iv_preview_gambar)
        btnPilihGambar = view.findViewById(R.id.btn_pilih_gambar)
        btnSimpanProduk = view.findViewById(R.id.btn_simpan_produk)
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, kategoriList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKategori.adapter = adapter
    }

    private fun setupClickListeners() {
        btnPilihGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            imagePickerLauncher.launch(intent)
        }

        btnSimpanProduk.setOnClickListener {
            simpanProduk()
        }
    }

    private fun simpanProduk() {
        val namaProduk = etNamaProduk.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()
        val hargaStr = etHarga.text.toString().trim()
        val stokStr = etStok.text.toString().trim()
        val kategori = spinnerKategori.selectedItem.toString()

        // Validasi input
        if (namaProduk.isEmpty()) {
            etNamaProduk.error = "Nama produk tidak boleh kosong"
            return
        }

        if (deskripsi.isEmpty()) {
            etDeskripsi.error = "Deskripsi tidak boleh kosong"
            return
        }

        if (hargaStr.isEmpty()) {
            etHarga.error = "Harga tidak boleh kosong"
            return
        }

        if (stokStr.isEmpty()) {
            etStok.error = "Stok tidak boleh kosong"
            return
        }

        val harga = hargaStr.toDoubleOrNull()
        val stok = stokStr.toIntOrNull()

        if (harga == null || harga <= 0) {
            etHarga.error = "Harga harus berupa angka yang valid"
            return
        }

        if (stok == null || stok < 0) {
            etStok.error = "Stok harus berupa angka yang valid"
            return
        }

        showProgressDialog("Menyimpan produk...")

        if (selectedImageUri != null) {
            uploadImageAndSaveProduct(namaProduk, deskripsi, harga, stok, kategori)
        } else {
            saveProductToFirestore(namaProduk, deskripsi, harga, stok, kategori, "")
        }
    }

    private fun uploadImageAndSaveProduct(
        namaProduk: String,
        deskripsi: String,
        harga: Double,
        stok: Int,
        kategori: String
    ) {
        val imageRef = storage.reference.child("products/${UUID.randomUUID()}.jpg")

        imageRef.putFile(selectedImageUri!!)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    saveProductToFirestore(namaProduk, deskripsi, harga, stok, kategori, uri.toString())
                }
            }
            .addOnFailureListener { exception ->
                hideProgressDialog()
                showToast("Gagal mengupload gambar: ${exception.message}")
            }
    }

    private fun saveProductToFirestore(
        namaProduk: String,
        deskripsi: String,
        harga: Double,
        stok: Int,
        kategori: String,
        imageUrl: String
    ) {
        val productId = UUID.randomUUID().toString()

        val produk = hashMapOf(
            "id" to productId,
            "name" to namaProduk,
            "description" to deskripsi,
            "price" to harga,
            "offerPercentage" to 0,
            "images" to listOf(imageUrl), // sesuai struktur yang kamu berikan
            "category" to kategori,
            "colors" to emptyList<String>(), // default kosong
            "sizes" to null, // bisa juga pakai emptyList()
            "createdAt" to com.google.firebase.Timestamp.now(),
            "stok" to stok, // jika ingin disimpan
            "isActive" to true
        )

        Log.d("TambahProdukFragment", "Menyimpan produk ke koleksi 'Products' dengan ID: $productId")


        firestore.collection("Products")
            .document(productId) // gunakan ID sebagai nama dokumen
            .set(produk)
            .addOnSuccessListener {
                hideProgressDialog()
                showToast("Produk berhasil ditambahkan")
                clearForm()
            }
            .addOnFailureListener { exception ->
                hideProgressDialog()
                showToast("Gagal menambahkan produk: ${exception.message}")
            }
    }


    private fun clearForm() {
        etNamaProduk.text.clear()
        etDeskripsi.text.clear()
        etHarga.text.clear()
        etStok.text.clear()
        spinnerKategori.setSelection(0)
        ivPreviewGambar.visibility = View.GONE
        selectedImageUri = null
    }
}