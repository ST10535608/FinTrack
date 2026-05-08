package com.makayla.fintrack.ui.savings

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.makayla.fintrack.adapter.SavingsAdapter
import com.makayla.fintrack.databinding.FragmentSavingsBinding
import com.makayla.fintrack.viewmodel.FinTrackViewModel
import java.text.DecimalFormat

class SavingsFragment : Fragment() {

    private var _binding: FragmentSavingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinTrackViewModel by activityViewModels()
    private val formatter = DecimalFormat("#,##0.00")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())

        viewModel.totalSaved.observe(viewLifecycleOwner) { total ->
            binding.tvTotalSaved.text = "Total saved: R ${formatter.format(total ?: 0.0)}"
        }

        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            if (goals.isNullOrEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvGoals.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvGoals.visibility = View.VISIBLE
                binding.rvGoals.adapter = SavingsAdapter(
                    goals,
                    onAddMoney = { goal -> showAddMoneyDialog(goal) },
                    onDelete = { goal -> viewModel.deleteGoal(goal) }
                )
            }
        }

        binding.fabAddGoal.setOnClickListener {
            showAddGoalDialog()
        }
    }

    private fun showAddGoalDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 40, 60, 20)
        }
        val nameInput = EditText(requireContext()).apply { hint = "Goal name (e.g. New Laptop)" }
        val amountInput = EditText(requireContext()).apply {
            hint = "Target amount (R)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(nameInput)
        layout.addView(amountInput)

        AlertDialog.Builder(requireContext())
            .setTitle("New Savings Goal")
            .setView(layout)
            .setPositiveButton("Create") { _, _ ->
                val name = nameInput.text.toString().trim()
                val amount = amountInput.text.toString().toDoubleOrNull()
                if (name.isNotEmpty() && amount != null && amount > 0) {
                    viewModel.addGoal(name, amount, "🎯")
                } else {
                    Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddMoneyDialog(goal: com.makayla.fintrack.data.model.SavingsGoal) {
        val input = EditText(requireContext()).apply {
            hint = "Amount to add (R)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setPadding(60, 40, 60, 20)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Add to ${goal.name}")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val amount = input.text.toString().toDoubleOrNull()
                if (amount != null && amount > 0) {
                    viewModel.addToGoal(goal, amount)
                } else {
                    Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}