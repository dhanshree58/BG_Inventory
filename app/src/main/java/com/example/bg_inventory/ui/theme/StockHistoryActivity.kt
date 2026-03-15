package com.example.bg_inventory.ui

import android.os.Bundle

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bg_inventory.adapter.StockHistoryAdapter
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.databinding.ActivityStockHistoryBinding
import kotlinx.coroutines.launch
import android.util.Log
import android.app.DatePickerDialog
import java.util.Calendar

class StockHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockHistoryBinding
    private lateinit var adapter: StockHistoryAdapter

    private var godownId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("FORCE_LOG", "APP STARTED – onCreate called")
        binding = ActivityStockHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)


        adapter = StockHistoryAdapter()
        binding.recyclerHistory.layoutManager = LinearLayoutManager(this)
        binding.recyclerHistory.adapter = adapter

        godownId = intent.getIntExtra("GODOWN_ID", -1)

        if (godownId == -1) {
            // No godown passed → show nothing or finish
            Log.d("DEBUG_APP", "godownId = $godownId, closing activity")
            return
        }




        fun loadFullHistory() {
            lifecycleScope.launch {
                val historyList =
                    AppDatabase.getDatabase(this@StockHistoryActivity)
                        .stockHistoryDao()
                        .getHistoryByGodown(godownId)

                adapter.submitList(historyList)
            }
        }

       fun showMonthPicker() {
            val cal = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, _ ->

                    val yearMonth =
                        String.format("%04d-%02d", year, month + 1)

                    lifecycleScope.launch {
                        val list =
                            AppDatabase.getDatabase(this@StockHistoryActivity)
                                .stockHistoryDao()
                                .getMonthlyHistory(godownId, yearMonth)

                        adapter.submitList(list)
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                1
            ).show()
        }

        loadFullHistory()

        binding.btnMonthly.setOnClickListener {
            showMonthPicker()
        }

    }
}
