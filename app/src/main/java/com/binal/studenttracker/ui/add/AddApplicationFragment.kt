package com.binal.studenttracker.ui.add

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.databinding.FragmentAddApplicationBinding
import com.binal.studenttracker.utils.MonthYearPicker
import com.binal.studenttracker.utils.ReminderScheduler
import com.binal.studenttracker.viewmodel.ApplicationViewModel
import java.util.Calendar

class AddApplicationFragment : Fragment() {

    private var _binding: FragmentAddApplicationBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ApplicationViewModel
    private var selectedDeadline: Long = System.currentTimeMillis()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddApplicationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[ApplicationViewModel::class.java]

        setupStatusDropdown()
        setupDatePicker()

        binding.btnSave.setOnClickListener {
            saveApplication()
        }

        binding.etIntake.setOnClickListener {
            MonthYearPicker.show(
                requireContext(),
                binding.etIntake.text.toString()
            ) { selectedIntake ->
                binding.etIntake.setText(selectedIntake)
            }
        }
    }

    private fun setupStatusDropdown() {
        val statusList = listOf(
            "Draft", "Applied", "Offer Received",
            "CAS Received", "Visa Applied", "Visa Approved", "Rejected"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            statusList
        )

        binding.etStatus.setAdapter(adapter)
        binding.etStatus.setText(statusList[0], false)
    }

    private fun setupDatePicker() {
        binding.etDeadline.setOnClickListener {

            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selectedDeadline

            DatePickerDialog(
                requireContext(),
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

    private fun saveApplication() {
        val university = binding.etUniversity.text.toString().trim()
        val course = binding.etCourse.text.toString().trim()
        val intake = binding.etIntake.text.toString().trim()
        val status = binding.etStatus.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (university.isEmpty()) {
            binding.etUniversity.error = "Enter university name"
            return
        }

        if (course.isEmpty()) {
            binding.etCourse.error = "Enter course name"
            return
        }

        if (intake.isEmpty()) {
            binding.etIntake.error = "Select intake"
            return
        }

        if (binding.etDeadline.text.toString().isEmpty()) {
            binding.etDeadline.error = "Select deadline"
            return
        }


        insertApplication(university, course, intake, status, notes)

    }

    private fun insertApplication(university: String, course: String, intake: String, status: String, notes: String) {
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

        ReminderScheduler.scheduleDeadlineReminder(requireContext(), application, 7)
        ReminderScheduler.scheduleDeadlineReminder(requireContext(), application, 3)
        ReminderScheduler.scheduleDeadlineReminder(requireContext(), application, 1)

        findNavController().popBackStack()

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}