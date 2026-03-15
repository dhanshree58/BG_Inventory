package com.example.bg_inventory.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bg_inventory.data.ProductSales
import com.example.bg_inventory.databinding.ItemTopSellingBinding

class TopSellingAdapter(
    private val list: List<ProductSales>
) : RecyclerView.Adapter<TopSellingAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemTopSellingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProductSales, position: Int) {
            binding.tvRank.text = "#${position + 1}"
            binding.tvProduct.text = item.productName
            binding.tvSold.text = "Sold: ${item.totalSold}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTopSellingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position], position)
    }

    override fun getItemCount(): Int = list.size
}
