package com.fajri.lostandfoundapp

import com.fajri.lostandfoundapp.database.laporan.LaporanDao
import com.fajri.lostandfoundapp.database.laporan.LaporanEntity

class LaporanRepository(private val dao: LaporanDao) {

    suspend fun tambahLaporan(laporan: LaporanEntity) = dao.tambahLaporan(laporan)

    suspend fun getBarangHilang() = dao.ambilSemuaBarangHilang()

    suspend fun getBarangDitemukan() = dao.ambilSemuaBarangDitemukan()
}
