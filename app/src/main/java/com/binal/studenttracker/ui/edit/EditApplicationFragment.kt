package com.binal.studenttracker.ui.edit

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
import com.binal.studenttracker.databinding.FragmentEditApplicationBinding
import com.binal.studenttracker.utils.MonthYearPicker
import com.binal.studenttracker.viewmodel.ApplicationViewModel
import java.util.Calendar

class EditApplicationFragment : Fragment() {

    private var _binding: FragmentEditApplicationBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ApplicationViewModel
    private var applicationId: Int = 0
    private var selectedDeadline: Long = System.currentTimeMillis()
    private var currentApplication: ApplicationEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditApplicationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[ApplicationViewModel::class.java]
        applicationId = arguments?.getInt("applicationId") ?: 0

        setupStatusDropdown()
        setupDatePicker()
        loadApplication()


        binding.btnUpdate.setOnClickListener {
            updateApplication()
        }

        binding.btnDelete.setOnClickListener {
            currentApplication?.let { application ->

                com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Application")
                    .setMessage("Are you sure you want to delete this application?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.delete(application)
                        findNavController().popBackStack()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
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

        val adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusList)
        binding.etStatus.setAdapter(adapter)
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

    private fun loadApplication() {
        viewModel.getApplicationById(applicationId).observe(viewLifecycleOwner) { app ->
            currentApplication = app
            selectedDeadline = app.deadline

            binding.etUniversity.setText(app.universityName)
            binding.etCourse.setText(app.courseName)
            binding.etIntake.setText(app.intake)
            binding.etStatus.setText(app.status, false)
            binding.etNotes.setText(app.notes)
            binding.etDeadline.setText(com.binal.studenttracker.utils.DateUtils.formatDate(app.deadline))
        }
    }

    private fun updateApplication() {

        val university = binding.etUniversity.text.toString().trim()
        val course = binding.etCourse.text.toString().trim()
        val intake = binding.etIntake.text.toString().trim()
        val status = binding.etStatus.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()


        updateApplicationData(
            university,
            course,
            intake,
            status,
            notes
        )
    }

    private fun updateApplicationData(
        university: String,
        course: String,
        intake: String,
        status: String,
        notes: String
    ) {

        val updatedApplication = ApplicationEntity(
            id = applicationId,
            universityName = university,
            courseName = course,
            intake = intake,
            deadline = selectedDeadline,
            status = status,
            notes = notes,
            isOfferReceived = status == "Offer Received"
        )

        viewModel.update(updatedApplication)
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}