package com.makayla.fintrack.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.makayla.fintrack.R
import com.makayla.fintrack.adapter.ExpenseAdapter
import com.makayla.fintrack.data.PrefsManager
import com.makayla.fintrack.databinding.FragmentDashboardBinding
import com.makayla.fintrack.ui.BudgetBottomSheet
import com.makayla.fintrack.viewmodel.FinTrackViewModel
import java.text.DecimalFormat
import java.util.Calendar
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinTrackViewModel by activityViewModels()
    private val formatter = DecimalFormat("#,##0.00")

    private var currentSpent = 0.0
    private var currentBudget = 5000.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupUserName()
        setupMonthLabel()
        setupRecyclerView()
        ChartHelper.setupChart(binding.pieChart)
        observeData()

        // Tap balance card to open budget setter
        binding.cardBalance.setOnClickListener {
            val sheet = BudgetBottomSheet(viewModel, currentBudget)
            sheet.show(parentFragmentManager, "BudgetSheet")
        }

        // See all expenses
        binding.tvSeeAll.setOnClickListener {
            findNavController().navigate(R.id.expenseListFragment)
        }
    }

    private fun setupGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private fun setupUserName() {
        // Get the user's real name from SharedPreferences
        val prefsManager = PrefsManager(requireContext())
        val name = prefsManager.getUserName()
        binding.tvName.text = if (name.isNotEmpty()) "$name 👋" else "Welcome 👋"
    }

    private fun setupMonthLabel() {
        val month = Calendar.getInstance()
            .getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())
        val year = Calendar.getInstance().get(Calendar.YEAR)
        binding.tvMonth.text = "$month $year"
    }

    private fun setupRecyclerView() {
        binding.rvRecentExpenses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentExpenses.adapter = ExpenseAdapter(emptyList()) { }
    }

    private fun observeData() {

        // Observe budget changes
        viewModel.monthlyBudget.observe(viewLifecycleOwner) { budget ->
            currentBudget = budget
            updateProgressBar(currentSpent, budget)
            binding.tvBudgetRemaining.text = "Budget: R ${formatter.format(budget)}"
        }

        // Observe total spent this month
        viewModel.monthlyTotal.observe(viewLifecycleOwner) { total ->
            currentSpent = total ?: 0.0
            binding.tvTotalSpent.text = "R ${formatter.format(currentSpent)}"
            updateProgressBar(currentSpent, currentBudget)
        }

        // Observe expense count this month
        viewModel.monthlyExpenseCount.observe(viewLifecycleOwner) { count ->
            binding.tvExpenseCount.text = (count ?: 0).toString()
        }

        // Observe total saved across all goals
        viewModel.totalSaved.observe(viewLifecycleOwner) { saved ->
            binding.tvTotalSaved.text = "R ${formatter.format(saved ?: 0.0)}"
        }

        // Observe category breakdown for pie chart
        viewModel.categoryBreakdown.observe(viewLifecycleOwner) { categories ->
            if (categories.isNullOrEmpty()) {
                binding.pieChart.visibility = View.GONE
                binding.tvChartEmpty.visibility = View.VISIBLE
            } else {
                binding.pieChart.visibility = View.VISIBLE
                binding.tvChartEmpty.visibility = View.GONE
                ChartHelper.updateChart(binding.pieChart, categories)
            }
        }

        // Observe recent expenses for the dashboard list
        viewModel.recentExpenses.observe(viewLifecycleOwner) { expenses ->
            if (expenses.isNullOrEmpty()) {
                binding.tvEmptyDashboard.visibility = View.VISIBLE
                binding.rvRecentExpenses.visibility = View.GONE
            } else {
                binding.tvEmptyDashboard.visibility = View.GONE
                binding.rvRecentExpenses.visibility = View.VISIBLE
                binding.rvRecentExpenses.adapter = ExpenseAdapter(expenses) { }
            }
        }
    }

    private fun updateProgressBar(spent: Double, budget: Double) {
        val percent = if (budget > 0) (spent / budget).coerceAtMost(1.0) else 0.0
        val percentInt = (percent * 100).toInt()
        binding.tvBudgetUsed.text = "$percentInt% used"

        // Turn red when over 90% of budget used
        val fillColor = if (percent >= 0.9) {
            android.graphics.Color.parseColor("#FF4E5B")
        } else {
            android.graphics.Color.parseColor("#00C97A")
        }
        binding.progressFill.setBackgroundColor(fillColor)

        binding.progressFill.viewTreeObserver.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    binding.progressFill.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    val parentWidth = (binding.progressFill.parent as View).width
                    val targetWidth = (parentWidth * percent).toInt()
                    android.animation.ValueAnimator.ofInt(
                        binding.progressFill.layoutParams.width, targetWidth
                    ).apply {
                        duration = 600L
                        addUpdateListener {
                            binding.progressFill.layoutParams.width = it.animatedValue as Int
                            binding.progressFill.requestLayout()
                        }
                        start()
                    }
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}