package com.fajri.lostandfoundapp

data class LaporanModel(
    val id: String? = "",
    val namaBarang: String? = "",
    val jenisKejadian: String? = "",
    val lokasi: String? = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val tanggal: String? = "",
    val deskripsi: String? = "",
    val userId: String? = "",
    val foto: String? = ""
)
