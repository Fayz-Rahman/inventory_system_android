package com.example.invsys.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.invsys.data.Item
import com.example.invsys.databinding.ItemSellCardBinding
import java.text.NumberFormat
import java.util.Locale

class SellItemAdapter(
    private val onSellItem: (Item) -> Unit
) : ListAdapter<Item, SellItemAdapter.SellItemViewHolder>(SellItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SellItemViewHolder {
        val binding = ItemSellCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SellItemViewHolder(binding, onSellItem)
    }

    override fun onBindViewHolder(holder: SellItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SellItemViewHolder(
        private val binding: ItemSellCardBinding,
        private val onSellItem: (Item) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) {
            val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
            binding.sellItemName.text = item.name
            val availabilityText = binding.root.context.getString(
                com.example.invsys.R.string.sell_item_meta_template,
                formatQuantity(item.quantity),
                currencyFormatter.format(item.price)
            )
            binding.sellItemMeta.text = availabilityText

            binding.buttonSell.setOnClickListener { onSellItem(item) }
        }

        private fun formatQuantity(quantity: Double): String {
            return if (quantity % 1.0 == 0.0) {
                quantity.toInt().toString()
            } else {
                String.format(Locale.getDefault(), "%.2f", quantity)
            }
        }
    }
}

class SellItemDiffCallback : DiffUtil.ItemCallback<Item>() {
    override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean = oldItem == newItem
}
