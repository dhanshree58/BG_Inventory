package com.example.bg_inventory.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.databinding.ActivityStockBinding
import com.example.bg_inventory.viewmodel.ProductViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.bg_inventory.data.ProductGodownSuggestion
import com.example.bg_inventory.utils.NotificationHelper



class StockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockBinding
    private lateinit var viewModel: ProductViewModel

    private var selectedSuggestion: ProductGodownSuggestion? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityStockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        setupProductSuggestions()



        binding.btnStockIn.setOnClickListener {
            updateStock(isStockIn = true)
        }

        binding.btnStockOut.setOnClickListener {
            updateStock(isStockIn = false)
        }

        binding.btnViewHistory.setOnClickListener {
            showGodownPicker { selectedGodownId ->
                openHistoryForGodown(selectedGodownId)
            }
        }

    }

    private fun setupProductSuggestions() {
        AppDatabase.getDatabase(this)
            .productGodownStockDao()
            .getProductGodownSuggestions()
            .observe(this) { list ->

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    list
                )
                binding.etProductName.setAdapter(adapter)
            }
        binding.etProductName.setOnItemClickListener { parent, _, position, _ ->

            val item = parent.getItemAtPosition(position)
                    as? ProductGodownSuggestion
                ?: return@setOnItemClickListener

            selectedSuggestion = item

            binding.etProductName.setText(
                "${item.productName} — ${item.godownName}",
                false
            )

            binding.tvGodown.text =
                "Godown: ${item.godownName}"

            binding.tvCurrentStock.text =
                "Current Stock: ${item.quantity}"
        }
    }




    private fun updateStock(isStockIn: Boolean) {



        val selection = selectedSuggestion
        if (selection == null) {
            Toast.makeText(this, "Select product from list", Toast.LENGTH_SHORT).show()
            return
        }

        val qty = binding.etStockQty.text.toString().toIntOrNull()
        if (qty == null || qty <= 0) {
            Toast.makeText(this, "Enter valid quantity", Toast.LENGTH_SHORT).show()
            return
        }



        if (isStockIn) {
            viewModel.stockInById(selection.productId, qty, selection.godownId)
        } else {
            viewModel.stockOutById(selection.productId, qty, selection.godownId)
        }


        lifecycleScope.launch{
            val latestQty = AppDatabase.getDatabase(this@StockActivity)
                .productGodownStockDao()
                .getQuantity(selection.productId, selection.godownId)


            withContext(Dispatchers.IO) {
                binding.tvCurrentStock.text =
                    "Current Stock: ${latestQty ?: 0}"

            }

        }




        NotificationHelper.checkLowStock(this)



    }


    private fun openHistoryForGodown(godownId: Int) {
        val intent = Intent(this, StockHistoryActivity::class.java)
        intent.putExtra("GODOWN_ID", godownId)
        startActivity(intent)
    }
    private fun showGodownPicker(onSelected: (Int) -> Unit) {
        lifecycleScope.launch {
            val godowns = AppDatabase.getDatabase(this@StockActivity)
                .godownDao()
                .getAllGodownsList()

            if (godowns.isEmpty()) {
                Toast.makeText(
                    this@StockActivity,
                    "No godowns available",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val names = godowns.map { it.name }.toTypedArray()

            AlertDialog.Builder(this@StockActivity)
                .setTitle("Select Godown")
                .setItems(names) { _, index ->
                    onSelected(godowns[index].id)
                }
                .setCancelable(true)
                .show()
        }
    }


}


