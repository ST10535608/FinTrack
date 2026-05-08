package com.makayla.fintrack.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.makayla.fintrack.databinding.BottomSheetBudgetBinding
import com.makayla.fintrack.viewmodel.FinTrackViewModel
import java.text.DecimalFormat

class BudgetBottomSheet(
    private val viewModel: FinTrackViewModel,
    private val currentBudget: Double
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetBudgetBinding? = null
    private val binding get() = _binding!!
    private val formatter = DecimalFormat("#,##0.00")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show current budget amount
        binding.tvCurrentBudget.text = "Current: R ${formatter.format(currentBudget)}"

        // Quick select buttons fill the input field
        binding.btn3000.setOnClickListener {
            binding.etBudgetAmount.setText("3000")
        }
        binding.btn5000.setOnClickListener {
            binding.etBudgetAmount.setText("5000")
        }
        binding.btn10000.setOnClickListener {
            binding.etBudgetAmount.setText("10000")
        }

        // Save button validates and saves
        binding.btnSaveBudget.setOnClickListener {
            val input = binding.etBudgetAmount.text.toString().trim()
            val amount = input.toDoubleOrNull()

            if (amount == null || amount <= 0) {
                Toast.makeText(
                    requireContext(),
                    "Please enter a valid amount",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Save via ViewModel
            viewModel.updateMonthlyBudget(amount)

            Toast.makeText(
                requireContext(),
                "Budget updated! 💰",
                Toast.LENGTH_SHORT
            ).show()

            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}