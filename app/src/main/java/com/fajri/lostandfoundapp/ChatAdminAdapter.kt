package com.fajri.lostandfoundapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fajri.lostandfoundapp.databinding.ItemChatAdminBinding
import com.fajri.lostandfoundapp.databinding.ItemChatUserBinding

class ChatAdminAdapter(private val listChat: List<ChatModel>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val ADMIN = 1
    private val USER = 2

    override fun getItemViewType(position: Int): Int {
        return if (listChat[position].pengirim == "admin") ADMIN else USER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == ADMIN) {
            val binding = ItemChatAdminBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            AdminViewHolder(binding)
        } else {
            val binding = ItemChatUserBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            UserViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val chat = listChat[position]
        if (holder is AdminViewHolder) holder.bind(chat)
        if (holder is UserViewHolder) holder.bind(chat)
    }

    override fun getItemCount(): Int = listChat.size

    class AdminViewHolder(private val binding: ItemChatAdminBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(chat: ChatModel) {
            binding.tvPesanAdmin.text = chat.pesan
            binding.tvJamAdmin.text = chat.jam
        }
    }

    class UserViewHolder(private val binding: ItemChatUserBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(chat: ChatModel) {
            binding.tvPesanUser.text = chat.pesan
            binding.tvJamUser.text = chat.jam
        }
    }
}
