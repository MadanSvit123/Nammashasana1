package com.nammashasane.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammashasane.databinding.ItemInscriptionBinding
import com.nammashasane.model.Inscription

class InscriptionAdapter(
    private val onClick: (Inscription) -> Unit
) : ListAdapter<Inscription, InscriptionAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInscriptionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemInscriptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(inscription: Inscription) {
            binding.tvTitle.text = inscription.title
            binding.tvTitleKannada.text = inscription.titleKannada
            binding.tvDynasty.text = "${inscription.dynasty} (${inscription.date})"
            binding.tvLocation.text = inscription.location
            binding.tvType.text = inscription.type

            val statusColor = if (inscription.isFound) 
                android.graphics.Color.parseColor("#4CAF50")
            else 
                android.graphics.Color.parseColor("#F44336")
            binding.tvStatus.setTextColor(statusColor)
            binding.tvStatus.text = if (inscription.isFound) "✓ Found" else "⚠ Missing"

            binding.root.setOnClickListener {
                onClick(inscription)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Inscription>() {
        override fun areItemsTheSame(oldItem: Inscription, newItem: Inscription): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Inscription, newItem: Inscription): Boolean {
            return oldItem == newItem
        }
    }
}
