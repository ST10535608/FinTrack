package com.makayla.fintrack.ui.dashboard

import android.graphics.Color
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.makayla.fintrack.data.dao.CategoryTotal
import com.makayla.fintrack.data.model.Category

/**
 * ChartHelper — sets up and updates the MPAndroidChart PieChart.
 * Keeping this logic separate from the Fragment keeps the code clean.
 */
object ChartHelper {

    // Colour for each category — matches our app's palette
    private val categoryColors = mapOf(
        Category.FOOD to Color.parseColor("#FF6B6B"),
        Category.TRANSPORT to Color.parseColor("#4ECDC4"),
        Category.ENTERTAINMENT to Color.parseColor("#A855F7"),
        Category.SHOPPING to Color.parseColor("#F59E0B"),
        Category.HEALTH to Color.parseColor("#EC4899"),
        Category.EDUCATION to Color.parseColor("#3B82F6"),
        Category.UTILITIES to Color.parseColor("#6B7280"),
        Category.OTHER to Color.parseColor("#8B9CB8")
    )

    /**
     * Configures the PieChart visual style.
     * Call this once in onViewCreated.
     */
    fun setupChart(chart: PieChart) {
        chart.apply {
            // Donut style — hole in the middle looks more modern
            isDrawHoleEnabled = true
            holeRadius = 58f
            transparentCircleRadius = 63f
            setHoleColor(Color.parseColor("#162035"))
            setTransparentCircleColor(Color.parseColor("#162035"))
            setTransparentCircleAlpha(80)

            // Center text
            centerText = "Spending"
            setCenterTextColor(Color.parseColor("#EDF2FF"))
            setCenterTextSize(14f)

            // Remove description label
            description.isEnabled = false

            // Legend styling
            legend.apply {
                isEnabled = true
                textColor = Color.parseColor("#7A8BA8")
                textSize = 11f
                formSize = 10f
                xEntrySpace = 12f
                yEntrySpace = 4f
            }

            // Remove rotation on touch for cleaner feel
            isRotationEnabled = false

            // Entry label styling
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(11f)

            // Use percentages
            setUsePercentValues(true)

            // Animation
            animateY(800)
        }
    }

    /**
     * Updates the chart with new category data.
     * Call this whenever the LiveData changes.
     */
    fun updateChart(chart: PieChart, data: List<CategoryTotal>) {
        if (data.isEmpty()) return

        // Build pie entries from category totals
        val entries = data.mapNotNull { categoryTotal ->
            try {
                val category = Category.valueOf(categoryTotal.category)
                PieEntry(categoryTotal.total.toFloat(), category.displayName)
            } catch (e: IllegalArgumentException) {
                null // Skip unknown categories safely
            }
        }

        // Match colours to categories in the same order
        val colors = data.mapNotNull { categoryTotal ->
            try {
                val category = Category.valueOf(categoryTotal.category)
                categoryColors[category]
            } catch (e: IllegalArgumentException) {
                null
            }
        }

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            sliceSpace = 3f
            selectionShift = 6f
            valueTextColor = Color.WHITE
            valueTextSize = 11f
            valueFormatter = PercentFormatter(chart)
        }

        chart.data = PieData(dataSet)
        chart.invalidate() // Refresh the chart
    }
}