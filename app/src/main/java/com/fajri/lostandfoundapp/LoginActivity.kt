package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // 🔥 GANTI DATABASE DENGAN FIREBASE AUTH
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val editTextEmail = findViewById<EditText>(R.id.editTextEmail)
        val editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        val buttonLogin = findViewById<Button>(R.id.buttonLogin)
        val buttonRegister = findViewById<Button>(R.id.buttonRegister)

        buttonLogin.setOnClickListener {
            val email = editTextEmail.text.toString().trim()
            val password = editTextPassword.text.toString().trim()

            if (email.isEmpty()) return@setOnClickListener showToast("Email tidak boleh kosong")
            if (password.isEmpty()) return@setOnClickListener showToast("Password tidak boleh kosong")

            lifecycleScope.launch {
                loginFirebase(email, password)
            }
        }

        buttonRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginFirebase(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                showToast("Login Berhasil!")

                // 🔥 SIMPAN EMAIL KE SESSION (TETAP SAMA)
                val shared = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                shared.edit().putString("EMAIL", email).apply()

                // Pindah ke dashboard
                val intent = Intent(this@LoginActivity, DashboardActivity::class.java)
                intent.putExtra("email_user", email)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                showToast("Email atau password salah!")
            }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
