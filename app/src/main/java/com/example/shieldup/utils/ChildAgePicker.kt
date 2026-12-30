package com.example.shieldup.utils

import android.app.DatePickerDialog
import android.content.Context
import com.example.shieldup.R
import java.util.Calendar

fun showChildAgePicker(
    context: Context,
    onAgeSelected: (Int) -> Unit
) {
    val calendar = Calendar.getInstance()

    DatePickerDialog(
        context,
        R.style.CustomDatePickerDialog,
        { _, year, month, day ->
            val age = calculateAge(year, month, day)
            onAgeSelected(age)   // ⭐ رجّعي العمر فقط
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
fun calculateAge(year: Int, month: Int, day: Int): Int {
    val today = Calendar.getInstance()
    val birthDate = Calendar.getInstance().apply {
        set(year, month, day)
    }

    var age = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR)

    if (today.get(Calendar.DAY_OF_YEAR) < birthDate.get(Calendar.DAY_OF_YEAR)) {
        age--
    }

    return age
}