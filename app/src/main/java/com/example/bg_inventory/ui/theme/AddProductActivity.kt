package com.example.bg_inventory.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.data.Product
import com.example.bg_inventory.data.ProductGodownStock
import com.example.bg_inventory.databinding.ActivityAddProductBinding
import kotlinx.coroutines.launch

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private var selectedGodownId: Int = -1
    private var selectedGodownName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSave.setOnClickListener { saveProduct() }
        binding.btnSelectGodown.setOnClickListener { showGodownSelectionDialog() }
    }

    private fun saveProduct() {

        val name = binding.etName.text.toString().trim()
        val category = binding.etCategory.text.toString().trim()
        val quantity = binding.etQuantity.text.toString().toIntOrNull()
        val limit = binding.etLimit.text.toString().toIntOrNull()

        if (name.isEmpty() || category.isEmpty() || quantity == null || limit == null) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedGodownId == -1) {
            Toast.makeText(this, "Please select a godown", Toast.LENGTH_SHORT).show()
            return
        }

        if (limit >= quantity) {

            Toast.makeText(this, "Low stock limit must be less than quantity", Toast.LENGTH_SHORT).show()
            return
        }

        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {


            val productId = db.productDao().insertAndGetId(
                Product(
                    name = name,
                    category = category,
                    quantity = quantity,
                    purchasePrice = binding.etPurchase.text.toString().toDoubleOrNull(),
                    sellingPrice = binding.etSelling.text.toString().toDoubleOrNull(),
                    stockLimit = limit
                )
            )


            db.productGodownStockDao().insert(
                ProductGodownStock(
                    productId = productId.toInt(),
                    godownId = selectedGodownId,
                    quantity = quantity
                )
            )

            runOnUiThread {
                Toast.makeText(this@AddProductActivity, "Product added", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun showGodownSelectionDialog() {

        AppDatabase.getDatabase(this)
            .godownDao()
            .getAllGodowns()
            .observe(this) { godowns ->

                if (godowns.isEmpty()) {
                    Toast.makeText(this, "Please add a godown first", Toast.LENGTH_SHORT).show()
                    return@observe
                }

                val names = godowns.map { it.name }.toTypedArray()

                AlertDialog.Builder(this)
                    .setTitle("Select Godown")
                    .setItems(names) { _, position ->
                        selectedGodownId = godowns[position].id
                        selectedGodownName = godowns[position].name
                        binding.btnSelectGodown.text = selectedGodownName
                    }
                    .show()
            }
    }
}
