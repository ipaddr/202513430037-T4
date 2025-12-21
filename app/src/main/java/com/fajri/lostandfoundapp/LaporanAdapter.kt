package com.fajri.lostandfoundapp

import android.content.Context
import android.widget.ArrayAdapter
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.fajri.lostandfoundapp.database.laporan.LaporanEntity

class LaporanAdapter(
    private val context: Context,
    private val daftarLaporan: List<LaporanEntity>
) : ArrayAdapter<LaporanEntity>(context, 0, daftarLaporan) {

    override fun getView(posisi: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.activity_item_laporan, parent, false)

        val laporan = daftarLaporan[posisi]

        view.findViewById<TextView>(R.id.tvNamaBarang).text = laporan.namaBarang
        view.findViewById<TextView>(R.id.tvKategoriBarang).text = laporan.jenisKejadian
        view.findViewById<TextView>(R.id.tvLokasi).text = laporan.lokasi   // ✔ FIX
        view.findViewById<TextView>(R.id.tvDetailBarang).text = laporan.deskripsi

        return view
    }
}

