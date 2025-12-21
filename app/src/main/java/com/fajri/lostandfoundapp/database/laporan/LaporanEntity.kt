package com.fajri.lostandfoundapp.database.laporan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "laporan")
data class LaporanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val namaBarang: String,
    val jenisKejadian: String,
    val lokasi: String,
    val latitude: Double?,
    val longitude: Double?,
    val tanggal: String,
    val deskripsi: String,
    val userId: String,
    val foto: String? = null // ⬅️ Ganti dari fotoPath → foto
)