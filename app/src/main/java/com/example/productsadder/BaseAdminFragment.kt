package com.example.productsadder

import android.app.ProgressDialog
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

abstract class BaseAdminFragment : Fragment() {

    protected val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    protected val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    protected val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    protected var progressDialog: ProgressDialog? = null

    protected fun showProgressDialog(message: String) {
        progressDialog = ProgressDialog(requireContext())
        progressDialog?.setMessage(message)
        progressDialog?.setCancelable(false)
        progressDialog?.show()
    }

    protected fun hideProgressDialog() {
        progressDialog?.dismiss()
        progressDialog = null
    }

    protected fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    protected fun showLongToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        hideProgressDialog()
    }
}