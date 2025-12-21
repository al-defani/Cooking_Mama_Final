package com.ghifarie.cookingmama

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ghifarie.cookingmama.databinding.ItemSearchHistoryBinding

class SearchHistoryAdapter(
    private var historyList: MutableList<String>,
    private val onItemClick: (String) -> Unit,   // Fungsi saat teks diklik
    private val onDeleteClick: (String) -> Unit  // Fungsi saat tombol X diklik
) : RecyclerView.Adapter<SearchHistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(val binding: ItemSearchHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemSearchHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val query = historyList[position]

        // Set teks riwayat
        holder.binding.tvHistoryText.text = query

        // Klik pada seluruh baris (untuk mencari ulang)
        holder.itemView.setOnClickListener {
            onItemClick(query)
        }

        // Klik pada tombol silang/hapus (X)
        holder.binding.btnDeleteHistory.setOnClickListener {
            onDeleteClick(query)
        }
    }

    override fun getItemCount() = historyList.size
}