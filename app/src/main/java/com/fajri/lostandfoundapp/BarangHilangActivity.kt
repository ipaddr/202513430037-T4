package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Button
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class BarangHilangActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BarangHilangAdapter

    // 🔹 Data asli dari Firebase
    private val listData = mutableListOf<LaporanModel>()

    // 🔹 Data hasil filter (search)
    private val filteredList = mutableListOf<LaporanModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang_hilang)

        findViewById<Button>(R.id.btnBarangDitemukan).setOnClickListener {
            startActivity(Intent(this, BarangDitemukanActivity::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        recyclerView = findViewById(R.id.rvBarangHilang)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = BarangHilangAdapter(filteredList) { laporan ->
            val intent = Intent(this, ChatBarangHilangActivity::class.java)
            startActivity(intent)
        }

        recyclerView.adapter = adapter

        setupSearch()
        loadBarangHilang()
    }

    // =============================
    // 🔍 SEARCH BARANG (FIXED)
    // =============================
    private fun setupSearch() {
        val searchView = findViewById<SearchView>(R.id.searchBarang)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val keyword = newText.orEmpty().lowercase()
                filteredList.clear()

                for (item in listData) {
                    val namaBarang = item.namaBarang ?: ""
                    if (namaBarang.lowercase().contains(keyword)) {
                        filteredList.add(item)
                    }
                }

                adapter.notifyDataSetChanged()
                return true
            }
        })
    }

    // =============================
    // 🔥 LOAD DATA FIREBASE
    // =============================
    private fun loadBarangHilang() {
        FirebaseDatabase.getInstance()
            .getReference("laporan")
            .orderByChild("jenisKejadian")
            .equalTo("Kehilangan")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    listData.clear()
                    filteredList.clear()

                    for (data in snapshot.children) {
                        val laporan = data.getValue(LaporanModel::class.java)
                        laporan?.let { listData.add(it) }
                    }

                    // 🔥 URUTKAN BERDASARKAN TANGGAL TERBARU
                    listData.sortByDescending { laporan ->
                        convertTanggalToMillis(laporan.tanggal)
                    }

                    // tampilkan semua data awal
                    filteredList.addAll(listData)
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@BarangHilangActivity,
                        "Gagal memuat data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun convertTanggalToMillis(tanggal: String?): Long {
        return try {
            val format = java.text.SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                java.util.Locale.getDefault()
            )
            format.parse(tanggal ?: "")?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

}
