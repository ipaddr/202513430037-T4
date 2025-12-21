package com.fajri.lostandfoundapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.fajri.lostandfoundapp.database.laporan.LaporanEntity

class LaporanAdapterRV(
    private val context: Context,
    private val list: List<LaporanEntity>,
    private val onItemClick: (LaporanEntity) -> Unit
) : RecyclerView.Adapter<LaporanAdapterRV.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaBarang: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvLokasi: TextView = itemView.findViewById(R.id.tvLokasi)
        val tvDeskripsi: TextView = itemView.findViewById(R.id.tvDeskripsi)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        val imgFoto: ImageView = itemView.findViewById(R.id.imgFoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_laporan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.tvNamaBarang.text = item.namaBarang
        holder.tvKategori.text = item.jenisKejadian
        holder.tvLokasi.text = item.lokasi
        holder.tvDeskripsi.text = item.deskripsi
        holder.tvTanggal.text = item.tanggal

        // Tampilkan foto dengan Glide
        if (!item.foto.isNullOrEmpty()) {
            Glide.with(context)
                .load(item.foto)
                .placeholder(R.drawable.bg_placeholder)
                .error(R.drawable.bg_placeholder)
                .into(holder.imgFoto)
        } else {
            holder.imgFoto.setImageResource(R.drawable.bg_placeholder)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = list.size
}