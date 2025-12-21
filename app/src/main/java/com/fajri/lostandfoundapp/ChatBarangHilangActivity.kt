package com.fajri.lostandfoundapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fajri.lostandfoundapp.databinding.ActivityChatBarangHilangBinding
import java.text.SimpleDateFormat
import java.util.*

class ChatBarangHilangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBarangHilangBinding
    private val listChat = ArrayList<ChatModel>()
    private lateinit var adapter: ChatAdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBarangHilangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ChatAdminAdapter(listChat)
        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = adapter

        val jam = SimpleDateFormat("HH:mm", Locale.getDefault())

        // contoh data
        listChat.add(ChatModel("user", "Halo, saya menemukan barang mirip seperti postingan tersebut", jam.format(Date())))
        listChat.add(ChatModel("user", "Anda bisa langsung datang ke Pusat Barang Hilang untuk membuktikannya dan mengambilnya kembali", jam.format(Date())))
        listChat.add(ChatModel("admin", "Baik, saya akan segera kesana", jam.format(Date())))
        adapter.notifyDataSetChanged()

        // 🔥 tombol back DIPISAH – HARUS DI LUAR tombol kirim!
        binding.btnBack.setOnClickListener {
            finish()
        }

        // tombol kirim
        binding.btnKirim.setOnClickListener {
            val pesan = binding.etPesan.text.toString().trim()

            if (pesan.isNotEmpty()) {

                val jamSekarang = jam.format(Date())

                listChat.add(
                    ChatModel(
                        pengirim = "user",
                        pesan = pesan,
                        jam = jamSekarang
                    )
                )

                adapter.notifyItemInserted(listChat.size - 1)
                binding.rvChat.scrollToPosition(listChat.size - 1)
                binding.etPesan.setText("")
            }
        }
    }
}
