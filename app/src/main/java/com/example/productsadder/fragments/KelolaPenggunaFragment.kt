package com.example.productsadder.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.productsadder.adapter.KelolaPenggunaAdapter
import com.example.productsadder.databinding.FragmentKelolaPenggunaBinding
import com.example.productsadder.models.User
import com.google.firebase.firestore.FirebaseFirestore

class KelolaPenggunaFragment : Fragment() {

    private var _binding: FragmentKelolaPenggunaBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: KelolaPenggunaAdapter
    private val firestore = FirebaseFirestore.getInstance()
    private val userList = mutableListOf<User>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKelolaPenggunaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        getUsers()
    }

    private fun setupRecyclerView() {
        adapter = KelolaPenggunaAdapter(userList) { user ->
            hapusUser(user)
        }
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUsers.adapter = adapter
    }

    private fun getUsers() {
        firestore.collection("user")
            .get()
            .addOnSuccessListener { result ->
                userList.clear()
                for (doc in result) {
                    val user = doc.toObject(User::class.java)
                    user.uid = doc.id // Ambil UID dari document ID
                    userList.add(user)
                }
                adapter.notifyDataSetChanged()
                binding.tvEmptyUsers.visibility = if (userList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal memuat data pengguna", Toast.LENGTH_SHORT).show()
            }
    }


    private fun hapusUser(user: User) {
        firestore.collection("user").document(user.uid)
            .delete()
            .addOnSuccessListener {
                userList.remove(user)
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Pengguna berhasil dihapus", Toast.LENGTH_SHORT).show()
                binding.tvEmptyUsers.visibility = if (userList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal menghapus pengguna", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}