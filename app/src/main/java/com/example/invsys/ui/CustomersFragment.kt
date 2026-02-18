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
import com.example.invsys.adapter.CustomerAdapter
import com.example.invsys.data.Customer
import com.example.invsys.databinding.DialogAddCustomerBinding
import com.example.invsys.databinding.FragmentCustomersBinding
import kotlinx.coroutines.launch

class CustomersFragment : Fragment() {

    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InventoryViewModel by activityViewModels {
        InventoryViewModelFactory(
            (requireActivity().application as InventoryApplication).database
        )
    }

    private lateinit var adapter: CustomerAdapter
    private var currentCustomers: List<Customer> = emptyList()
    private var currentQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CustomerAdapter()
        binding.recyclerCustomers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCustomers.adapter = adapter

        binding.headerSearch.textHeaderTitle.text = getString(com.example.invsys.R.string.toolbar_customers_title)
        binding.headerSearch.editSearch.hint = getString(com.example.invsys.R.string.search_customers_hint)
        binding.headerSearch.iconSearch.contentDescription = getString(com.example.invsys.R.string.search_customers_hint)
        binding.headerSearch.buttonAnalytics.apply {
            visibility = View.VISIBLE
            setOnClickListener { AnalyticsBottomSheetFragment().show(childFragmentManager, AnalyticsBottomSheetFragment.TAG) }
        }
        binding.headerSearch.editSearch.doOnTextChanged { text, _, _, _ ->
            currentQuery = text?.toString()?.trim().orEmpty()
            filterCustomers()
        }

        binding.fabAddCustomer.setOnClickListener { showAddCustomerDialog() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allCustomers.collect { customers ->
                    currentCustomers = customers
                    filterCustomers()
                }
            }
        }
    }

    private fun filterCustomers() {
        val filtered = if (currentQuery.isBlank()) {
            currentCustomers
        } else {
            currentCustomers.filter { customer ->
                customer.name.contains(currentQuery, true) ||
                    (customer.email?.contains(currentQuery, true) == true) ||
                    (customer.phone?.contains(currentQuery, true) == true)
            }
        }
        adapter.submitList(filtered)
    }

    private fun showAddCustomerDialog() {
        val dialogBinding = DialogAddCustomerBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = Dialog(requireContext()).apply {
            setContentView(dialogBinding.root)
            window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setOnShowListener {
                val targetWidth = (this@CustomersFragment.resources.displayMetrics.widthPixels * 0.92f).toInt()
                window?.setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        dialogBinding.editCustomerName.doOnTextChanged { _, _, _, _ ->
            dialogBinding.editCustomerName.error = null
        }
        dialogBinding.buttonCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.buttonCloseDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.buttonSave.setOnClickListener {
            val name = dialogBinding.editCustomerName.text?.toString().orEmpty().trim()
            if (name.isBlank()) {
                dialogBinding.editCustomerName.error = getString(com.example.invsys.R.string.error_customer_name)
                return@setOnClickListener
            }
            viewModel.addCustomer(
                name = name,
                email = dialogBinding.editCustomerEmail.text?.toString()?.trim().takeIf { !it.isNullOrEmpty() },
                phone = dialogBinding.editCustomerPhone.text?.toString()?.trim().takeIf { !it.isNullOrEmpty() },
                notes = dialogBinding.editCustomerNotes.text?.toString()?.trim().takeIf { !it.isNullOrEmpty() }
            )
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "CustomersFragment"
    }
}
