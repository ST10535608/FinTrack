package com.makayla.fintrack.ui.expenses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.makayla.fintrack.R
import com.makayla.fintrack.adapter.ExpenseAdapter
import com.makayla.fintrack.databinding.FragmentExpenseListBinding
import com.makayla.fintrack.viewmodel.FinTrackViewModel

class ExpenseListFragment : Fragment() {

    private var _binding: FragmentExpenseListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinTrackViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up RecyclerView
        binding.rvAllExpenses.layoutManager = LinearLayoutManager(requireContext())

        // FAB navigates to Add Expense screen
        binding.fabAddExpense.setOnClickListener {
            findNavController().navigate(R.id.action_expenseList_to_addExpense)
        }

        // Observe all expenses and update the list
        viewModel.allExpenses.observe(viewLifecycleOwner) { expenses ->
            if (expenses.isNullOrEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvAllExpenses.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvAllExpenses.visibility = View.VISIBLE
                binding.rvAllExpenses.adapter = ExpenseAdapter(
                    expenses,
                    onClick = { expense ->
                        // Tap to edit
                        val bundle = Bundle().apply {
                            putInt("expenseId", expense.id)
                        }
                        findNavController().navigate(
                            R.id.action_expenseList_to_editExpense,
                            bundle
                        )
                    },
                    onLongClick = { expense ->
                        // Long press to delete
                        viewModel.deleteExpense(expense)
                    }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}