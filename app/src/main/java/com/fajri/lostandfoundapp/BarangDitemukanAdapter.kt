package com.fajri.lostandfoundapp

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BarangDitemukanAdapter(
    private val context: Context,
    private val data: List<LaporanModel>,
    private val onChatClicked: (LaporanModel) -> Unit
) : RecyclerView.Adapter<BarangDitemukanAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaBarang: TextView = view.findViewById(R.id.tvNamaBarang)
        val tvKategori: TextView = view.findViewById(R.id.tvKategori)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasi)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvDeskripsi: TextView = view.findViewById(R.id.tvDeskripsi)
        val btnStatus: TextView = view.findViewById(R.id.btnStatus)
        val btnChat: ImageView = view.findViewById(R.id.btnChat)
        val tvDetailBarang: TextView = view.findViewById(R.id.tvDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang_ditemukan, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]

        holder.tvNamaBarang.text = item.namaBarang
        holder.tvKategori.text = item.jenisKejadian
        holder.tvLokasi.text = item.lokasi
        holder.tvTanggal.text = item.tanggal
        holder.tvDeskripsi.text = item.deskripsi

        holder.btnStatus.text = "Status"

        holder.btnStatus.setOnClickListener {
            val options = arrayOf("Diproses", "Selesai")
            AlertDialog.Builder(context)
                .setTitle("Pilih Status")
                .setItems(options) { _, which ->
                    holder.btnStatus.text = "Status: ${options[which]}"
                }
                .show()
        }

        holder.btnChat.setOnClickListener {
            val intent = Intent(context, ChatAdminDitemukanActivity::class.java)
            context.startActivity(intent)
        }

        // 🔥 DETAIL BARANG
        holder.tvDetailBarang.setOnClickListener {
            val intent = Intent(context, DetailBarangActivity::class.java)
            intent.putExtra("namaBarang", item.namaBarang)
            intent.putExtra("kategori", item.jenisKejadian)
            intent.putExtra("lokasi", item.lokasi)
            intent.putExtra("tanggal", item.tanggal)
            intent.putExtra("deskripsi", item.deskripsi)
            intent.putExtra("foto", item.foto)
            context.startActivity(intent)
        }
    }
}
