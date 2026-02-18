package com.example.invsys.ui

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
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
import com.example.invsys.MainActivity
import com.example.invsys.R
import com.example.invsys.adapter.SellItemAdapter
import com.example.invsys.data.Customer
import com.example.invsys.data.Item
import com.example.invsys.databinding.DialogSellItemBinding
import com.example.invsys.databinding.FragmentSellBinding
import kotlinx.coroutines.launch

class SellFragment : Fragment() {

    private var _binding: FragmentSellBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InventoryViewModel by activityViewModels {
        InventoryViewModelFactory(
            (requireActivity().application as InventoryApplication).database
        )
    }

    private lateinit var adapter: SellItemAdapter
    private var currentItems: List<Item> = emptyList()
    private var currentCustomers: List<Customer> = emptyList()
    private var currentQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSellBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SellItemAdapter { item ->
            showSellDialog(item)
        }

        binding.recyclerSellItems.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerSellItems.adapter = adapter

        binding.headerSearch.textHeaderTitle.text = getString(R.string.toolbar_sell_title)
        binding.headerSearch.editSearch.hint = getString(R.string.search_sell_hint)
        binding.headerSearch.iconSearch.contentDescription = getString(R.string.search_sell_hint)
        binding.headerSearch.buttonAnalytics.apply {
            visibility = View.VISIBLE
            setOnClickListener { AnalyticsBottomSheetFragment().show(childFragmentManager, AnalyticsBottomSheetFragment.TAG) }
        }
        binding.headerSearch.editSearch.doOnTextChanged { text, _, _, _ ->
            currentQuery = text?.toString()?.trim().orEmpty()
            filterItems()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allItems.collect { items ->
                    currentItems = items
                    filterItems()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allCustomers.collect { customers ->
                    currentCustomers = customers
                }
            }
        }
    }

    private fun filterItems() {
        val filtered = if (currentQuery.isBlank()) {
            currentItems
        } else {
            currentItems.filter { item ->
                item.name.contains(currentQuery, true) ||
                    item.unit.contains(currentQuery, true) ||
                    item.currency.contains(currentQuery, true)
            }
        }
        adapter.submitList(filtered)
    }

    private fun showSellDialog(item: Item) {
        val dialogBinding = DialogSellItemBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = Dialog(requireContext()).apply {
            setContentView(dialogBinding.root)
            window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setOnShowListener {
                val targetWidth = (this@SellFragment.resources.displayMetrics.widthPixels * 0.92f).toInt()
                window?.setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        dialogBinding.textItemName.text = item.name
        dialogBinding.textAvailable.text = getString(R.string.sell_available_format, item.quantity, item.unit)
        dialogBinding.groupCustomer.isVisible = false
        dialogBinding.switchAttachCustomer.isChecked = false
        dialogBinding.autoCustomer.setText("")

        var selectedCustomer: Customer? = null
        val names = currentCustomers.map { it.name }
        val dropdownAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
        dialogBinding.autoCustomer.setAdapter(dropdownAdapter)
        dialogBinding.autoCustomer.setOnItemClickListener { _, _, position, _ ->
            selectedCustomer = currentCustomers.getOrNull(position)
        }
        dialogBinding.autoCustomer.doOnTextChanged { text, _, _, _ ->
            val typed = text?.toString().orEmpty()
            selectedCustomer = currentCustomers.firstOrNull { it.name.equals(typed, ignoreCase = true) }
        }

        dialogBinding.switchAttachCustomer.setOnCheckedChangeListener { _, isChecked ->
            dialogBinding.groupCustomer.isVisible = isChecked
            if (!isChecked) {
                dialogBinding.autoCustomer.setText("")
                selectedCustomer = null
            }
        }

        dialogBinding.buttonGoToCustomers.setOnClickListener {
            dialog.dismiss()
            (activity as? MainActivity)?.openCustomersTab()
        }

        dialogBinding.buttonCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.buttonCloseDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.buttonConfirmSell.setOnClickListener {
            dialogBinding.textQuantityError.visibility = View.GONE
            val quantity = dialogBinding.editQuantity.text?.toString()?.toDoubleOrNull() ?: 0.0
            if (quantity <= 0.0) {
                dialogBinding.textQuantityError.text = getString(R.string.error_quantity_positive)
                dialogBinding.textQuantityError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (quantity > item.quantity) {
                dialogBinding.textQuantityError.text = getString(R.string.error_quantity_exceeds, item.quantity)
                dialogBinding.textQuantityError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val attachCustomer = dialogBinding.switchAttachCustomer.isChecked
            val customerId = when {
                attachCustomer && selectedCustomer == null -> {
                    Toast.makeText(requireContext(), R.string.error_select_customer, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                attachCustomer -> selectedCustomer?.id
                else -> null
            }

            viewModel.sellItem(item, quantity, customerId)
            dialog.dismiss()
            Toast.makeText(requireContext(), getString(R.string.toast_sale_success, item.name), Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SellFragment"
    }
}
