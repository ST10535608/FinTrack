package com.makayla.fintrack.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.makayla.fintrack.data.model.SavingsGoal
import com.makayla.fintrack.databinding.ItemSavingsGoalBinding
import java.text.DecimalFormat

class SavingsAdapter(
    private val goals: List<SavingsGoal>,
    private val onAddMoney: (SavingsGoal) -> Unit,
    private val onDelete: (SavingsGoal) -> Unit
) : RecyclerView.Adapter<SavingsAdapter.GoalViewHolder>() {

    private val formatter = DecimalFormat("#,##0.00")

    inner class GoalViewHolder(val binding: ItemSavingsGoalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val binding = ItemSavingsGoalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GoalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        with(holder.binding) {
            tvGoalEmoji.text = goal.emoji
            tvGoalName.text = goal.name
            tvGoalProgressText.text =
                "R ${formatter.format(goal.savedAmount)} of R ${formatter.format(goal.targetAmount)}"
            tvGoalPercent.text = "${goal.progressPercent.toInt()}%"

            // Animate progress bar
            val percent = (goal.progressPercent / 100f).coerceAtMost(1f)
            root.post {
                val parentWidth = (progressFill.parent as android.view.View).width
                progressFill.layoutParams.width = (parentWidth * percent).toInt()
                progressFill.requestLayout()
            }

            // Tap to add money
            root.setOnClickListener { onAddMoney(goal) }

            // Long press to delete
            root.setOnLongClickListener {
                onDelete(goal)
                true
            }
        }
    }

    override fun getItemCount() = goals.size
}