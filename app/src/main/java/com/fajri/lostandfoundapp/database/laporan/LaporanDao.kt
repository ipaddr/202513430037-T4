package com.fajri.lostandfoundapp.database.laporan

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LaporanDao {

    @Insert
    suspend fun tambahLaporan(laporan: LaporanEntity)

    // PERBAIKAN: huruf besar disamakan dengan input form
    @Query("SELECT * FROM laporan WHERE jenisKejadian='Kehilangan' ORDER BY id DESC")
    suspend fun ambilSemuaBarangHilang(): List<LaporanEntity>

    @Query("SELECT * FROM laporan WHERE jenisKejadian='Menemukan' ORDER BY id DESC")
    suspend fun ambilSemuaBarangDitemukan(): List<LaporanEntity>

    @Query("SELECT COUNT(*) FROM laporan WHERE userId = :userId")
    fun countLaporanByUser(userId: String): Int

    @Query("SELECT COUNT(*) FROM laporan WHERE userId = :userId AND jenisKejadian = 'Menemukan'")
    fun countBarangDitemukanByUser(userId: String): Int
    
    // Query untuk statistik global
    @Query("SELECT COUNT(*) FROM laporan WHERE jenisKejadian = 'Kehilangan'")
    suspend fun countTotalKehilangan(): Int
    
    @Query("SELECT COUNT(*) FROM laporan WHERE jenisKejadian = 'Menemukan'")
    suspend fun countTotalPenemuan(): Int
    
    @Query("SELECT COUNT(*) FROM laporan")
    suspend fun countTotalLaporan(): Int
    
    // Query untuk cek apakah database kosong
    @Query("SELECT COUNT(*) FROM laporan")
    fun countAll(): Int
}
