package com.fajri.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import java.io.File

class DetailBarangActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_barang)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvNamaBarang = findViewById<TextView>(R.id.tvNamaBarang)
        val tvKategori = findViewById<TextView>(R.id.tvKategori)
        val tvLokasi = findViewById<TextView>(R.id.tvLokasi)
        val lat = intent.getDoubleExtra("latitude",0.0)
        val lon = intent.getDoubleExtra("longitude",0.0)
        val tvDeskripsi = findViewById<TextView>(R.id.tvDeskripsi)
        val tvTanggal = findViewById<TextView>(R.id.tvTanggal)
        val btnHubungi = findViewById<Button>(R.id.btnHubungiAdmin)
        val imgBarang = findViewById<ImageView>(R.id.imgBarang)

        // GET DATA dari Intent
        val namaBarang = intent.getStringExtra("namaBarang") ?: "-"
        val kategori = intent.getStringExtra("kategori") ?: "-"
        val lokasi = intent.getStringExtra("lokasi") ?: "-"
        val deskripsi = intent.getStringExtra("deskripsi") ?: "-"
        val tanggal = intent.getStringExtra("tanggal") ?: "-"
        val fotoUrl = intent.getStringExtra("foto")
        Log.d("DEBUG_FOTO", "Foto URL diterima: '$fotoUrl'")

        // SET TEXT
        tvNamaBarang.text = "Nama Barang: $namaBarang"
        tvKategori.text = "Kategori: $kategori"
        tvLokasi.text = "Lokasi Terakhir: $lokasi"
        tvDeskripsi.text = "Deskripsi: $deskripsi"
        tvTanggal.text = "Tanggal Ditemukan/Hilang: $tanggal"

        // TAMPILKAN FOTO DENGAN GLIDE
        loadPhoto(fotoUrl, imgBarang)

        // BACK
        btnBack.setOnClickListener { finish() }

    }

    private fun loadPhoto(fotoUrl: String?, imgBarang: ImageView) {
        if (fotoUrl.isNullOrEmpty() || fotoUrl == "null") {
            imgBarang.setImageResource(R.drawable.bg_placeholder)
            Log.d("DEBUG_FOTO", "Foto URL kosong atau null")
            return
        }

        try {
            val file = File(fotoUrl)
            Log.d("DEBUG_FOTO", "Mencoba memuat foto dari: $fotoUrl")
            Log.d("DEBUG_FOTO", "File exists: ${file.exists()}")
            Log.d("DEBUG_FOTO", "File absolute path: ${file.absolutePath}")
            Log.d("DEBUG_FOTO", "File can read: ${file.canRead()}")

            if (file.exists() && file.canRead()) {
                // Load file langsung karena file ada di external files dir aplikasi
                // yang bisa diakses langsung tanpa FileProvider
                Log.d("DEBUG_FOTO", "Loading photo dengan Glide dari file: ${file.absolutePath}")
                
                Glide.with(this)
                    .load(file)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.bg_placeholder)
                    .error(R.drawable.bg_placeholder)
                    .into(imgBarang)
            } else {
                // Jika file tidak ada di path yang diberikan, coba beberapa alternatif
                Log.w("DEBUG_FOTO", "File tidak ditemukan di path: $fotoUrl")
                
                // Coba load dengan path alternatif (jika path relatif)
                val alternativePaths = listOf(
                    fotoUrl,
                    File(getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), File(fotoUrl).name).absolutePath,
                    File(cacheDir, File(fotoUrl).name).absolutePath
                )
                
                var loaded = false
                for (altPath in alternativePaths) {
                    val altFile = File(altPath)
                    if (altFile.exists() && altFile.canRead()) {
                        Log.d("DEBUG_FOTO", "File ditemukan di path alternatif: $altPath")
                        Glide.with(this)
                            .load(altFile)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .placeholder(R.drawable.bg_placeholder)
                            .error(R.drawable.bg_placeholder)
                            .into(imgBarang)
                        loaded = true
                        break
                    }
                }
                
                if (!loaded) {
                    Log.e("DEBUG_FOTO", "File tidak ditemukan di semua path yang dicoba")
                    imgBarang.setImageResource(R.drawable.bg_placeholder)
                }
            }
        } catch (e: Exception) {
            Log.e("DEBUG_FOTO", "Error loading photo: ${e.message}", e)
            imgBarang.setImageResource(R.drawable.bg_placeholder)
        }
    }
}