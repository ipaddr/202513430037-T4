package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfilActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        auth = FirebaseAuth.getInstance()

        val txtUsername = findViewById<TextView>(R.id.txtUsername)
        val txtEmail = findViewById<TextView>(R.id.txtEmail)
        val txtStatus = findViewById<TextView>(R.id.txtStatus)
        val txtHp = findViewById<TextView>(R.id.txtHp)
        val txtAlamat = findViewById<TextView>(R.id.txtAlamat)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        btnBack.setOnClickListener { finish() }

        // 🔐 Ambil user yang sedang login
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User belum login!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val uid = currentUser.uid

        // 🔥 Ambil data dari Firebase Realtime Database
        val dbRef = FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)

        dbRef.get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    txtUsername.text = snapshot.child("username").value.toString()
                    txtEmail.text = snapshot.child("email").value.toString()
                    txtStatus.text = snapshot.child("status").value.toString()
                    txtHp.text = snapshot.child("noHp").value.toString()
                    txtAlamat.text = snapshot.child("alamat").value.toString()
                } else {
                    Toast.makeText(
                        this,
                        "Data profil tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }

        // ========== LOGOUT ==========
        btnLogout.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
