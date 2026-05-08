package com.makayla.fintrack.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.makayla.fintrack.data.model.Expense
import com.makayla.fintrack.databinding.ItemExpenseBinding
import java.text.DecimalFormat

class ExpenseAdapter(
    private val expenses: List<Expense>,
    private val onClick: (Expense) -> Unit = {},
    private val onLongClick: (Expense) -> Unit = {}
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    private val formatter = DecimalFormat("#,##0.00")

    inner class ExpenseViewHolder(val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]
        with(holder.binding) {
            tvCategoryEmoji.text = expense.category.emoji
            tvDescription.text = expense.description
            tvCategory.text = expense.category.displayName
            tvAmount.text = "- R ${formatter.format(expense.amount)}"

            // Tap to edit
            root.setOnClickListener { onClick(expense) }

            // Long press to delete
            root.setOnLongClickListener {
                onLongClick(expense)
                true
            }
        }
    }

    override fun getItemCount() = expenses.size
}