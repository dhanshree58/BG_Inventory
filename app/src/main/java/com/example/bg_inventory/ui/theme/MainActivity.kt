package com.example.bg_inventory.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bg_inventory.R
import com.example.bg_inventory.adapter.ProductAdapter
import com.example.bg_inventory.data.Product
import com.example.bg_inventory.databinding.ActivityMainBinding
import com.example.bg_inventory.utils.NotificationHelper
import com.example.bg_inventory.viewmodel.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.widget.Button
import android.widget.EditText


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter

    private var godownId: Int = -1





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.checkLowStock(this)


        godownId = intent.getIntExtra("GODOWN_ID", -1)


        // ViewBinding setup
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ViewModel
        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        // RecyclerView + Adapter
        adapter = ProductAdapter(
            onEdit = { product ->
                openEditDialog(product)
            },
            onDelete = { product ->
                showDeleteDialog(product)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Observe product list from database
        viewModel.liveProducts.observe(this) { productList ->
            adapter.submitList(productList)
        }
        binding.searchView.setOnQueryTextListener(
            object : androidx.appcompat.widget.SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    adapter.filter(query ?: "")
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    adapter.filter(newText ?: "")
                    return true
                }
            }
        )






        // Floating Action Button → Add Product
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload products when coming back from AddProduct screen
        viewModel.loadProducts()
    }
    private fun showDeleteDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.name}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteProduct(product)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun openEditDialog(product: Product) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottomsheet_edit_product, null)
        dialog.setContentView(view)

        val etName = view.findViewById<EditText>(R.id.etName)
        val etCategory = view.findViewById<EditText>(R.id.etCategory)
        val etQuantity = view.findViewById<EditText>(R.id.etQuantity)
        val etSelling = view.findViewById<EditText>(R.id.etSelling)
        val etLowQty = view.findViewById<EditText>(R.id.etLowQty)
        val btnUpdate = view.findViewById<Button>(R.id.btnUpdate)

        // Pre-fill data
        etName.setText(product.name)
        etCategory.setText(product.category)
        etQuantity.setText(product.quantity.toString())
        etSelling.setText(product.sellingPrice?.toString() ?: "")
        etLowQty.setText(product.stockLimit.toString())

        btnUpdate.setOnClickListener {

            val updated = product.copy(
                name = etName.text.toString(),
                category = etCategory.text.toString(),
                sellingPrice = etSelling.text.toString().toDoubleOrNull(),
                stockLimit = etLowQty.text.toString().toIntOrNull() ?: product.stockLimit
            )

            viewModel.updateProduct(updated)
            dialog.dismiss()
        }

        dialog.show()
    }






}