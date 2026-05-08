package com.makayla.fintrack.ui.expenses

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.makayla.fintrack.data.model.Category
import com.makayla.fintrack.databinding.FragmentAddExpenseBinding
import com.makayla.fintrack.viewmodel.FinTrackViewModel

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinTrackViewModel by activityViewModels()
    private var selectedCategory = Category.FOOD

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show default category
        updateCategoryDisplay()

        // Tap the category field to open picker dialog
        binding.spinnerCategory.setOnClickListener {
            showCategoryPicker()
        }

        binding.btnSaveExpense.setOnClickListener {
            saveExpense()
        }
    }

    private fun showCategoryPicker() {
        // Build list of all categories with emoji + name
        val categoryItems = Category.values()
            .map { "${it.emoji}  ${it.displayName}" }
            .toTypedArray()

        // Find current selection index
        val currentIndex = Category.values().indexOf(selectedCategory)

        AlertDialog.Builder(requireContext())
            .setTitle("Select Category")
            .setSingleChoiceItems(categoryItems, currentIndex) { dialog, which ->
                // Update selected category
                selectedCategory = Category.values()[which]
                updateCategoryDisplay()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateCategoryDisplay() {
        // Update the category field to show current selection
        binding.spinnerCategory.setText(
            "${selectedCategory.emoji}  ${selectedCategory.displayName}"
        )
    }

    private fun saveExpense() {
        val amountText = binding.etAmount.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        if (amountText.isEmpty()) {
            Toast.makeText(requireContext(),
                "Please enter an amount", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.isEmpty()) {
            Toast.makeText(requireContext(),
                "Please enter a description", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(requireContext(),
                "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.addExpense(amount, description, selectedCategory)
        Toast.makeText(requireContext(), "Expense saved! 💰", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}