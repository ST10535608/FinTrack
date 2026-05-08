package com.makayla.fintrack.ui.expenses

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.makayla.fintrack.data.model.Category
import com.makayla.fintrack.data.model.Expense
import com.makayla.fintrack.databinding.FragmentEditExpenseBinding
import com.makayla.fintrack.viewmodel.FinTrackViewModel
import kotlinx.coroutines.launch

class EditExpenseFragment : Fragment() {

    private var _binding: FragmentEditExpenseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinTrackViewModel by activityViewModels()

    private var selectedCategory = Category.FOOD
    private var expenseId: Int = -1
    private var originalExpense: Expense? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        expenseId = arguments?.getInt("expenseId", -1) ?: -1

        loadExpense()

        // Tap category field to open picker
        binding.spinnerCategory.setOnClickListener {
            showCategoryPicker()
        }

        binding.btnUpdateExpense.setOnClickListener { updateExpense() }
        binding.btnDeleteExpense.setOnClickListener { deleteExpense() }
    }

    private fun showCategoryPicker() {
        val categoryItems = Category.values()
            .map { "${it.emoji}  ${it.displayName}" }
            .toTypedArray()

        val currentIndex = Category.values().indexOf(selectedCategory)

        AlertDialog.Builder(requireContext())
            .setTitle("Select Category")
            .setSingleChoiceItems(categoryItems, currentIndex) { dialog, which ->
                selectedCategory = Category.values()[which]
                updateCategoryDisplay()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateCategoryDisplay() {
        binding.spinnerCategory.text =
            "${selectedCategory.emoji}  ${selectedCategory.displayName}"
    }

    private fun loadExpense() {
        if (expenseId == -1) return

        lifecycleScope.launch {
            val expense = viewModel.getExpenseById(expenseId)
            expense?.let {
                originalExpense = it
                selectedCategory = it.category
                binding.etAmount.setText(it.amount.toString())
                binding.etDescription.setText(it.description)
                updateCategoryDisplay()
            }
        }
    }

    private fun updateExpense() {
        val amountText = binding.etAmount.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        if (amountText.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(),
                "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(requireContext(),
                "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        originalExpense?.let { original ->
            val updated = original.copy(
                amount = amount,
                description = description,
                category = selectedCategory
            )
            viewModel.updateExpense(updated)
            Toast.makeText(requireContext(),
                "Expense updated! ✅", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    private fun deleteExpense() {
        originalExpense?.let { expense ->
            viewModel.deleteExpense(expense)
            Toast.makeText(requireContext(),
                "Expense deleted", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}