package com.example.bg_inventory.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bg_inventory.R
import com.example.bg_inventory.adapter.GodownAdapter
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.data.Godown
import com.example.bg_inventory.databinding.ActivityWelcomeBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WelcomeScreen : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    private val adapter by lazy {
        GodownAdapter {}
    }




    private var selectedGodownId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeGodowns()

        binding.btnProduct.setOnClickListener {
            openActivity(MainActivity::class.java)
        }

        binding.btnStock.setOnClickListener {
            openActivity(StockActivity::class.java)
        }


        binding.btnTopSell.setOnClickListener {
            openActivity(TopSellingActivity::class.java)
        }

        binding.btnAddGodown.setOnClickListener {
            showAddGodownDialog()
        }
    }

    // ---------------- RecyclerView ----------------
    private fun setupRecyclerView() {
        binding.rvGodowns.adapter = adapter

        binding.rvGodowns.layoutManager = LinearLayoutManager(this)
        binding.rvGodowns.adapter = adapter
    }

    // -------- AUTO UPDATE GODOWN LIST --------
    private fun observeGodowns() {
        AppDatabase.getDatabase(this)
            .godownDao()
            .getAllGodowns()
            .observe(this) { godowns ->
                adapter.submitList(godowns)
            }
    }

    // -------- OPEN ACTIVITY --------
    private fun openActivity(cls: Class<*>) {

        // Product Manager does NOT need godown
        if (cls == MainActivity::class.java) {
            startActivity(Intent(this, cls))
            return
        }

        if (cls == StockActivity::class.java) {
            startActivity(Intent(this, cls))
            return
        }

        if (cls == TopSellingActivity::class.java) {
            startActivity(Intent(this, cls))
            return
        }

        val intent = Intent(this, cls)
        intent.putExtra("GODOWN_ID", selectedGodownId)
        startActivity(intent)
    }

    private fun showAddGodownDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_godown, null)

        val etName = dialogView.findViewById<android.widget.EditText>(R.id.etGodownName)
        val etAddress = dialogView.findViewById<android.widget.EditText>(R.id.etGodownAddress)

        AlertDialog.Builder(this)
            .setTitle("Add Godown")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val address = etAddress.text.toString().trim()

                if (name.isNotEmpty()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        AppDatabase.getDatabase(this@WelcomeScreen)
                            .godownDao()
                            .insert(Godown(name = name, address = address))
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()


    }

}
