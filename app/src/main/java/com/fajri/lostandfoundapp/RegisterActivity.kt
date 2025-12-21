package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fajri.lostandfoundapp.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityRegisterBinding

    // 🔥 Realtime Database
    private val dbRef = FirebaseDatabase.getInstance().getReference("users")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Dropdown Status
        val statusList = listOf("Mahasiswa", "Dosen", "Staff")
        val adapterStatus =
            ArrayAdapter(this, android.R.layout.simple_list_item_1, statusList)
        binding.dropdownStatus.setAdapter(adapterStatus)

        binding.btnBack.setOnClickListener { finish() }

        binding.buttonRegister.setOnClickListener {
            val username = binding.edtUsername.text.toString().trim()
            val email = binding.edtEmail.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()
            val noHp = binding.edtHp.text.toString().trim()
            val alamat = binding.edtAlamat.text.toString().trim()
            val status = binding.dropdownStatus.text.toString().trim()

            when {
                username.isEmpty() -> return@setOnClickListener toast("Username tidak boleh kosong")
                email.isEmpty() -> return@setOnClickListener toast("Email tidak boleh kosong")
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    return@setOnClickListener toast("Email tidak valid")
                password.length < 6 ->
                    return@setOnClickListener toast("Password minimal 6 karakter")
                status.isEmpty() -> return@setOnClickListener toast("Status belum dipilih")
                noHp.isEmpty() -> return@setOnClickListener toast("No HP tidak boleh kosong")
                alamat.isEmpty() -> return@setOnClickListener toast("Alamat tidak boleh kosong")
            }

            lifecycleScope.launch {
                registerFirebase(username,email, password, status, noHp, alamat)
            }
        }
    }

    private fun registerFirebase(
        username: String,
        email: String,
        password: String,
        status: String,
        noHp: String,
        alamat: String
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser!!.uid

                // 🔥 SIMPAN DATA USER KE REALTIME DATABASE
                val userData = mapOf(
                    "username" to username,
                    "email" to email,
                    "status" to status,
                    "noHp" to noHp,
                    "alamat" to alamat
                )

                dbRef.child(uid).setValue(userData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
