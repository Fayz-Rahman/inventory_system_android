package com.example.invsys.ui

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.invsys.InventoryApplication
import com.example.invsys.InventoryViewModel
import com.example.invsys.InventoryViewModelFactory
import com.example.invsys.R
import com.example.invsys.adapter.ItemAdapter
import com.example.invsys.data.Item
import com.example.invsys.databinding.DialogAddItemBinding
import com.example.invsys.databinding.FragmentStockBinding
import kotlinx.coroutines.launch
import java.util.Locale

class StockFragment : Fragment() {

    private var _binding: FragmentStockBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InventoryViewModel by activityViewModels {
        InventoryViewModelFactory(
            (requireActivity().application as InventoryApplication).database
        )
    }

    private lateinit var adapter: ItemAdapter
    private var currentItems: List<Item> = emptyList()
    private var currentQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ItemAdapter(
            onEditItem = { item ->
                showEditItemDialog(item)
            },
            onDeleteItem = { item ->
                viewModel.deleteItem(item)
            }
        )

        binding.recyclerViewItems.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewItems.adapter = adapter

        binding.headerSearch.textHeaderTitle.text = getString(R.string.toolbar_stock_title)
        binding.headerSearch.editSearch.hint = getString(R.string.search_items_hint)
        binding.headerSearch.iconSearch.contentDescription = getString(R.string.search_items_hint)
        binding.headerSearch.buttonAnalytics.apply {
            visibility = View.VISIBLE
            setOnClickListener { AnalyticsBottomSheetFragment().show(childFragmentManager, AnalyticsBottomSheetFragment.TAG) }
        }
        binding.headerSearch.editSearch.doOnTextChanged { text, _, _, _ ->
            currentQuery = text?.toString()?.trim().orEmpty()
            filterAndSubmitItems()
        }

        binding.fabAddItem.setOnClickListener {
            showAddItemDialog()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allItems.collect { items ->
                    currentItems = items
                    filterAndSubmitItems()
                }
            }
        }
    }

    private fun filterAndSubmitItems() {
        val query = currentQuery
        val filteredItems = if (query.isBlank()) {
            currentItems
        } else {
            currentItems.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                    item.unit.contains(query, ignoreCase = true) ||
                    item.currency.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filteredItems)
    }

    private fun showAddItemDialog() {
        val dialogBinding = DialogAddItemBinding.inflate(LayoutInflater.from(requireContext()))
        val addItemDialog = createDialog(dialogBinding)

        dialogBinding.buttonAddItem.setOnClickListener {
            val itemName = dialogBinding.editTextName.text.toString().trim()
            val itemQuantity = dialogBinding.editTextQuantity.text.toString().toDoubleOrNull() ?: 0.0
            val itemPrice = dialogBinding.editTextCost.text.toString().toDoubleOrNull() ?: 0.0
            val itemUnit = dialogBinding.editTextUnit.text.toString().trim()
            val itemCurrency = dialogBinding.editTextCurrency.text.toString().trim()

            if (itemName.isNotBlank()) {
                viewModel.addNewItem(itemName, itemPrice, itemQuantity, itemUnit, itemCurrency)
            }
            addItemDialog.dismiss()
        }

        dialogBinding.buttonCancel.setOnClickListener { addItemDialog.dismiss() }
        dialogBinding.buttonCloseDialog.setOnClickListener { addItemDialog.dismiss() }

        addItemDialog.show()
    }

    private fun showEditItemDialog(item: Item) {
        val dialogBinding = DialogAddItemBinding.inflate(LayoutInflater.from(requireContext()))

        dialogBinding.editTextName.setText(item.name)
        dialogBinding.editTextQuantity.setText(String.format(Locale.getDefault(), "%.2f", item.quantity))
        dialogBinding.editTextUnit.setText(item.unit)
        dialogBinding.editTextCost.setText(String.format(Locale.getDefault(), "%.2f", item.price))
        dialogBinding.editTextCurrency.setText(item.currency)
        dialogBinding.buttonAddItem.text = getString(R.string.action_save_item)

        val editDialog = createDialog(dialogBinding)

        dialogBinding.buttonAddItem.setOnClickListener {
            val updatedName = dialogBinding.editTextName.text.toString().trim()
            val updatedQuantity = dialogBinding.editTextQuantity.text.toString().toDoubleOrNull() ?: 0.0
            val updatedPrice = dialogBinding.editTextCost.text.toString().toDoubleOrNull() ?: 0.0
            val updatedUnit = dialogBinding.editTextUnit.text.toString().trim()
            val updatedCurrency = dialogBinding.editTextCurrency.text.toString().trim()

            if (updatedName.isNotBlank()) {
                val updatedItem = item.copy(
                    name = updatedName,
                    quantity = updatedQuantity,
                    price = updatedPrice,
                    unit = updatedUnit,
                    currency = updatedCurrency
                )
                viewModel.updateItem(updatedItem)
            }
            editDialog.dismiss()
        }

        dialogBinding.buttonCancel.setOnClickListener { editDialog.dismiss() }
        dialogBinding.buttonCloseDialog.setOnClickListener { editDialog.dismiss() }

        editDialog.show()
    }

    private fun createDialog(dialogBinding: DialogAddItemBinding): Dialog {
        return Dialog(requireContext()).apply {
            setContentView(dialogBinding.root)
            window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setOnShowListener {
                val targetWidth = (this@StockFragment.resources.displayMetrics.widthPixels * 0.92f).toInt()
                window?.setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "StockFragment"
    }
}
