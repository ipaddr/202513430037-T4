package com.fajri.lostandfoundapp

import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fajri.lostandfoundapp.database.laporan.LaporanEntity

class BarangHilangAdapter(
    private val list: List<LaporanModel>,
    private val onHubungiClick: (LaporanModel) -> Unit
) : RecyclerView.Adapter<BarangHilangAdapter.ViewHolder>() {


    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaBarang: TextView = view.findViewById(R.id.tvNamaBarang)
        val tvKategori: TextView = view.findViewById(R.id.tvKategori)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasi)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvDeskripsi: TextView = view.findViewById(R.id.tvDeskripsi)
        val tvDetail: TextView = view.findViewById(R.id.tvDetail)
        val btnHubungiAdmin: Button = view.findViewById(R.id.btnHubungiAdmin)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang_hilang, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.tvNamaBarang.text = data.namaBarang
        holder.tvKategori.text = data.jenisKejadian
        holder.tvLokasi.text = data.lokasi
        holder.tvTanggal.text = data.tanggal
        holder.tvDeskripsi.text = data.deskripsi

        holder.tvDetail.text = "Lihat Detail"
        holder.tvDetail.paintFlags = holder.tvDetail.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        // 🔥 TOMBOL DETAIL
        holder.tvDetail.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailBarangActivity::class.java)
            intent.putExtra("namaBarang", data.namaBarang)
            intent.putExtra("kategori", data.jenisKejadian)
            intent.putExtra("lokasi", data.lokasi)
            intent.putExtra("tanggal", data.tanggal)
            intent.putExtra("deskripsi", data.deskripsi)
            intent.putExtra("foto", data.foto) // ⬅️ KIRIM FOTO!
            holder.itemView.context.startActivity(intent)
        }

        // TOMBOL HUBUNGI PEMILIK
        holder.btnHubungiAdmin.setOnClickListener {
            onHubungiClick(data)
        }
    }

    override fun getItemCount(): Int = list.size
}
