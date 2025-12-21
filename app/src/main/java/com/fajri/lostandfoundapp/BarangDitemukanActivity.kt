package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class BarangDitemukanActivity : AppCompatActivity() {

    private lateinit var adapter: BarangDitemukanAdapter
    private lateinit var searchView: SearchView

    private val listData = mutableListOf<LaporanModel>()
    private val filteredList = mutableListOf<LaporanModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang_ditemukan)

        val rv = findViewById<RecyclerView>(R.id.rvBarangDitemukan)
        rv.layoutManager = LinearLayoutManager(this)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnBarangHilang).setOnClickListener {
            startActivity(Intent(this, BarangHilangActivity::class.java))
            finish()
        }

        adapter = BarangDitemukanAdapter(this, filteredList) { laporan ->
            val intent = Intent(this, DetailBarangActivity::class.java)
            intent.putExtra("namaBarang", laporan.namaBarang)
            intent.putExtra("kategori", laporan.jenisKejadian)
            intent.putExtra("lokasi", laporan.lokasi)
            intent.putExtra("deskripsi", laporan.deskripsi)
            intent.putExtra("tanggal", laporan.tanggal)
            intent.putExtra("foto", laporan.foto)
            startActivity(intent)
        }

        rv.adapter = adapter

        setupSearch()
        loadBarangDitemukan()
    }

    // =========================
    // 🔍 SEARCH BARANG DITEMUKAN
    // =========================
    private fun setupSearch() {
        searchView = findViewById(R.id.searchBarang)
        searchView.queryHint = "Cari nama barang..."

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val keyword = newText?.lowercase() ?: ""
                filteredList.clear()

                for (item in listData) {
                    val namaBarang = item.namaBarang?.lowercase() ?: ""
                    if (namaBarang.contains(keyword)) {
                        filteredList.add(item)
                    }
                }

                adapter.notifyDataSetChanged()
                return true
            }
        })
    }

    // =========================
    // 🔥 LOAD DATA FIREBASE
    // =========================
    private fun loadBarangDitemukan() {
        FirebaseDatabase.getInstance()
            .getReference("laporan")
            .orderByChild("jenisKejadian")
            .equalTo("Menemukan")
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

                    filteredList.addAll(listData)
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@BarangDitemukanActivity,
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
