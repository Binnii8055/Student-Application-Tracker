package com.binal.studenttracker.ui.edit

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.databinding.ActivityEditApplicationBinding
import com.binal.studenttracker.viewmodel.ApplicationViewModel
import kotlinx.coroutines.launch

class EditApplicationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditApplicationBinding
    private lateinit var viewModel: ApplicationViewModel

    private var applicationId = -1
    private var currentApplication: ApplicationEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditApplicationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ApplicationViewModel::class.java]

        applicationId = intent.getIntExtra("application_id", -1)

        loadApplication()

        binding.btnUpdate.setOnClickListener {
            updateApplication()
        }
    }

    private fun loadApplication() {
        lifecycleScope.launch {
            currentApplication = viewModel.getApplicationByIdOnce(applicationId)

            currentApplication?.let {
                binding.etUniversity.setText(it.universityName)
                binding.etCourse.setText(it.courseName)
                binding.etIntake.setText(it.intake)
                binding.etStatus.setText(it.status)
                binding.etNotes.setText(it.notes)
            }
        }
    }

    private fun updateApplication() {
        val old = currentApplication ?: return

        val updatedApplication = old.copy(
            universityName = binding.etUniversity.text.toString().trim(),
            courseName = binding.etCourse.text.toString().trim(),
            intake = binding.etIntake.text.toString().trim(),
            status = binding.etStatus.text.toString().trim(),
            notes = binding.etNotes.text.toString().trim()
        )

        viewModel.update(updatedApplication)
        finish()
    }
}