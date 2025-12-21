package com.fajri.lostandfoundapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fajri.lostandfoundapp.databinding.ActivityChatAdminDitemukanBinding
import java.text.SimpleDateFormat
import java.util.*

class ChatAdminDitemukanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatAdminDitemukanBinding
    private val listChat = ArrayList<ChatModel>()
    private lateinit var adapter: ChatAdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatAdminDitemukanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ChatAdminAdapter(listChat)
        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = adapter

        val jam = SimpleDateFormat("HH:mm", Locale.getDefault())

        // contoh chat
        listChat.add(ChatModel("user", "Halo, saya menemukan sebuah barang", jam.format(Date())))
        listChat.add(ChatModel("admin", "Anda bisa langsung mengantarkannya ke Pusat Barang Hilang", jam.format(Date())))
        listChat.add(ChatModel("user", "Baik, saya akan mengantarnya segera", jam.format(Date())))
        adapter.notifyDataSetChanged()

        binding.btnBack.setOnClickListener { finish() }

        binding.btnKirim.setOnClickListener {
            val pesan = binding.etPesan.text.toString().trim()

            if (pesan.isNotEmpty()) {
                val jamSekarang = jam.format(Date())

                listChat.add(ChatModel("user", pesan, jamSekarang))
                adapter.notifyItemInserted(listChat.size - 1)

                binding.rvChat.scrollToPosition(listChat.size - 1)
                binding.etPesan.setText("")
            }
        }
    }
}
