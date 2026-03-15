package com.example.bg_inventory.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bg_inventory.data.Product
import com.example.bg_inventory.databinding.ItemProductBinding
import com.example.bg_inventory.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductAdapter(
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var productList: List<Product> = emptyList()
    private var fullList: List<Product> = emptyList()

    fun submitList(list: List<Product>) {
        fullList = list
        productList = list
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        productList = if (query.isBlank()) {
            fullList
        } else {
            fullList.filter {
                it.name.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }


    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {

            binding.tvName.text = product.name
            binding.tvCategory.text = "Category: ${product.category}"
            binding.tvQuantity.text = "Quantity: ${product.quantity}"


            if (product.quantity <= product.stockLimit) {
                binding.tvLowStock.visibility = View.VISIBLE
                binding.tvName.setTextColor(Color.RED)
            } else {
                binding.tvLowStock.visibility = View.GONE
                binding.tvName.setTextColor(Color.BLACK)
            }






            binding.btnEdit.setOnClickListener {
                onEdit(product)
            }

            binding.btnDelete.setOnClickListener {
                onDelete(product)
            }

            // 👇 FETCH GODOWN NAME SAFELY
            val context = binding.root.context
            val db = AppDatabase.getDatabase(context)

            CoroutineScope(Dispatchers.IO).launch {
                val godownName =
                    db.productGodownStockDao()
                        .getGodownNameForProduct(product.id)

                withContext(Dispatchers.Main) {
                    binding.tvGodown.text =
                        if (godownName != null)
                            "Godown : $godownName"
                        else
                            "Godown : -"
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(productList[position])
    }

    override fun getItemCount(): Int = productList.size
}
