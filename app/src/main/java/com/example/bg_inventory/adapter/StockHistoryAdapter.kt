package com.example.bg_inventory.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bg_inventory.data.StockHistory
import com.example.bg_inventory.databinding.ItemStockHistoryBinding

class StockHistoryAdapter :
    RecyclerView.Adapter<StockHistoryAdapter.HistoryViewHolder>() {

    private var historyList: List<StockHistory> = emptyList()

    fun submitList(list: List<StockHistory>) {
        historyList = list
        notifyDataSetChanged()
    }

    inner class HistoryViewHolder(
        private val binding: ItemStockHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StockHistory) {
            binding.tvDate.text = item.date
            binding.tvTime.text = item.time
            binding.tvProduct.text = item.productName
            binding.tvType.text = item.type
            binding.tvQty.text = item.quantity.toString()
            binding.tvOpening.text = item.openingStock.toString()
            binding.tvClosing.text = item.closingStock.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemStockHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(historyList[position])
    }

    override fun getItemCount(): Int = historyList.size
}
