package com.example.bg_inventory.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.databinding.ActivityTopSellingBinding
import kotlinx.coroutines.launch
import com.example.bg_inventory.adapter.TopSellingAdapter

class TopSellingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTopSellingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTopSellingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerTopSelling.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {


            val list = AppDatabase
                .getDatabase(this@TopSellingActivity)
                .stockHistoryDao()
                .getTopSellingProducts()

            binding.recyclerTopSelling.adapter = TopSellingAdapter(list)
        }
    }
}