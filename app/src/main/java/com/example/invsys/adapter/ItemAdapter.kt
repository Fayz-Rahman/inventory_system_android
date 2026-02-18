package com.example.invsys.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.invsys.R
import com.example.invsys.data.Item
import com.example.invsys.databinding.ItemListCardBinding

private const val LOW_STOCK_THRESHOLD = 10

class ItemAdapter(
    private val onEditItem: (Item) -> Unit,
    private val onDeleteItem: (Item) -> Unit
) : ListAdapter<Item, ItemAdapter.ItemViewHolder>(ItemDiffCallback()) {

    class ItemViewHolder(
        private val binding: ItemListCardBinding,
        private val onEditItem: (Item) -> Unit,
        private val onDeleteItem: (Item) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) {
            val context = binding.root.context

            binding.cardItemName.text = item.name
            binding.cardItemQuantityTag.text = "${item.quantity} ${item.unit}"

            if (item.quantity <= LOW_STOCK_THRESHOLD) {

                binding.cardStatusText.setText(R.string.status_low_stock)
                
                binding.cardStatusDot.backgroundTintList = 
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorStatusLowStock))
                

                binding.cardItemQuantityTag.setBackgroundResource(R.drawable.bg_tag_low_stock)

            } else {

                binding.cardStatusText.setText(R.string.status_in_stock)

                binding.cardStatusDot.backgroundTintList = 
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorStatusInStock))

                binding.cardItemQuantityTag.setBackgroundResource(R.drawable.bg_tag_units)
            }

            binding.buttonEdit.setOnClickListener { onEditItem(item) }
            binding.buttonDelete.setOnClickListener { onDeleteItem(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemListCardBinding.inflate(layoutInflater, parent, false)
        return ItemViewHolder(binding, onEditItem, onDeleteItem)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }
}

class ItemDiffCallback : DiffUtil.ItemCallback<Item>() {
    override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
        return oldItem == newItem
    }
}
