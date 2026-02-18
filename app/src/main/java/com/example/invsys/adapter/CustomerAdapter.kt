package com.example.invsys.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.invsys.data.Customer
import com.example.invsys.databinding.ItemCustomerCardBinding

class CustomerAdapter : ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CustomerViewHolder(private val binding: ItemCustomerCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(customer: Customer) {
            binding.customerName.text = customer.name
            binding.customerEmail.text = customer.email?.ifBlank { binding.root.context.getString(com.example.invsys.R.string.customer_email_placeholder) }
                ?: binding.root.context.getString(com.example.invsys.R.string.customer_email_placeholder)
            binding.customerPhone.text = customer.phone?.ifBlank { binding.root.context.getString(com.example.invsys.R.string.customer_phone_placeholder) }
                ?: binding.root.context.getString(com.example.invsys.R.string.customer_phone_placeholder)
            val notesText = customer.notes?.takeIf { it.isNotBlank() }
            binding.customerNotes.visibility = if (notesText != null) View.VISIBLE else View.GONE
            binding.customerNotes.text = notesText
        }
    }
}

class CustomerDiffCallback : DiffUtil.ItemCallback<Customer>() {
    override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean = oldItem == newItem
}
