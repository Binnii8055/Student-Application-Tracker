package com.binal.studenttracker.utils

import android.content.Context
import android.view.LayoutInflater
import android.widget.NumberPicker
import androidx.appcompat.app.AlertDialog
import com.binal.studenttracker.R
import java.util.Calendar

object MonthYearPicker {

    fun show(
        context: Context,
        selectedIntake: String = "",
        onSelected: (String) -> Unit
    ) {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.dialog_month_year_picker, null)

        val monthPicker = view.findViewById<NumberPicker>(R.id.monthPicker)
        val yearPicker = view.findViewById<NumberPicker>(R.id.yearPicker)

        val months = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)

        var selectedMonthIndex = calendar.get(Calendar.MONTH)
        var selectedYear = currentYear

        if (selectedIntake.isNotEmpty()) {
            val parts = selectedIntake.split(" ")
            if (parts.size == 2) {
                selectedMonthIndex = months.indexOf(parts[0]).takeIf { it >= 0 } ?: selectedMonthIndex
                selectedYear = parts[1].toIntOrNull() ?: selectedYear
            }
        }

        monthPicker.minValue = 0
        monthPicker.maxValue = months.size - 1
        monthPicker.displayedValues = months
        monthPicker.value = selectedMonthIndex

        yearPicker.minValue = currentYear - 1
        yearPicker.maxValue = currentYear + 6
        yearPicker.value = selectedYear

        AlertDialog.Builder(context)
            .setTitle("Select Intake")
            .setView(view)
            .setPositiveButton("OK") { _, _ ->
                onSelected("${months[monthPicker.value]} ${yearPicker.value}")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}