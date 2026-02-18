package com.example.invsys.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.invsys.InventoryApplication
import com.example.invsys.InventoryViewModel
import com.example.invsys.InventoryViewModelFactory
import com.example.invsys.databinding.BottomSheetAnalyticsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class AnalyticsBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAnalyticsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InventoryViewModel by activityViewModels {
        InventoryViewModelFactory(
            (requireActivity().application as InventoryApplication).database
        )
    }

    private val currencyFormatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.dailyCard.textMetricLabel.text = getString(com.example.invsys.R.string.analytics_daily)
        binding.weeklyCard.textMetricLabel.text = getString(com.example.invsys.R.string.analytics_weekly)
        binding.monthlyCard.textMetricLabel.text = getString(com.example.invsys.R.string.analytics_monthly)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.analyticsSnapshot.collectLatest { snapshot ->
                binding.dailyCard.textMetricValue.text = currencyFormatter.format(snapshot.dailyRevenue)
                binding.weeklyCard.textMetricValue.text = currencyFormatter.format(snapshot.weeklyRevenue)
                binding.monthlyCard.textMetricValue.text = currencyFormatter.format(snapshot.monthlyRevenue)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AnalyticsBottomSheet"
    }
}
