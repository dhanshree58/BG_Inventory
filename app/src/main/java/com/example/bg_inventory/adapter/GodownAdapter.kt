package com.example.bg_inventory.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bg_inventory.R
import com.example.bg_inventory.data.Godown

class GodownAdapter(
    private val onClick: (Godown) -> Unit   // ✅ CORRECT
) : ListAdapter<Godown, GodownAdapter.GodownViewHolder>(Diff()) {

    class GodownViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGodownName: TextView = itemView.findViewById(R.id.tvGodown)
        val tvGodownAddress: TextView = itemView.findViewById(R.id.tvGodownAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GodownViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_godown, parent, false)
        return GodownViewHolder(view)
    }

    override fun onBindViewHolder(holder: GodownViewHolder, position: Int) {
        val godown = getItem(position)

        holder.tvGodownName.text = godown.name
        holder.tvGodownAddress.text = godown.address

        // ✅ CLICK HANDLER (MOST IMPORTANT)
        holder.itemView.setOnClickListener {
            onClick(godown)
        }
    }

    class Diff : DiffUtil.ItemCallback<Godown>() {
        override fun areItemsTheSame(old: Godown, new: Godown) = old.id == new.id
        override fun areContentsTheSame(old: Godown, new: Godown) = old == new
    }
}
