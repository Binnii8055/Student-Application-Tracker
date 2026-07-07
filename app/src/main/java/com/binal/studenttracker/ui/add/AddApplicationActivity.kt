package com.binal.studenttracker.ui.add

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.databinding.ActivityAddApplicationBinding
import com.binal.studenttracker.viewmodel.ApplicationViewModel
import java.util.Calendar

class AddApplicationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddApplicationBinding
    private lateinit var viewModel: ApplicationViewModel
    private var selectedDeadline: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddApplicationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ApplicationViewModel::class.java]

        setupStatusDropdown()
        setupDatePicker()

        binding.btnSave.setOnClickListener {

            val university = binding.etUniversity.text.toString().trim()
            val course = binding.etCourse.text.toString().trim()
            val intake = binding.etIntake.text.toString().trim()
            val status = binding.etStatus.text.toString().trim()
            val notes = binding.etNotes.text.toString().trim()

            if (university.isEmpty()) {
                binding.etUniversity.error = "Enter university name"
                return@setOnClickListener
            }

            if (course.isEmpty()) {
                binding.etCourse.error = "Enter course name"
                return@setOnClickListener
            }

            if (binding.etDeadline.text.toString().isEmpty()) {
                binding.etDeadline.error = "Select deadline"
                return@setOnClickListener
            }

            val application = ApplicationEntity(
                universityName = university,
                courseName = course,
                intake = intake,
                deadline = selectedDeadline,
                status = status,
                notes = notes,
                isOfferReceived = status == "Offer Received"
            )

            viewModel.insert(application)
            finish()
        }
    }

    private fun setupStatusDropdown() {

        val statusList = listOf(
            "Draft",
            "Applied",
            "Offer Received",
            "Conditional Offer",
            "Unconditional Offer",
            "CAS Received",
            "Visa Applied",
            "Visa Approved",
            "Rejected"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            statusList
        )

        binding.etStatus.setAdapter(adapter)

        // Default value
        binding.etStatus.setText(statusList[0], false)
    }
    private fun setupDatePicker() {
        binding.etDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDeadline = calendar.timeInMillis
                    binding.etDeadline.setText("$day/${month + 1}/$year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }
}