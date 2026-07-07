package com.binal.studenttracker.ui.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.binal.studenttracker.R
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.databinding.FragmentHomeBinding
import com.binal.studenttracker.ui.adapter.ApplicationAdapter
import com.binal.studenttracker.utils.DateUtils
import com.binal.studenttracker.viewmodel.ApplicationViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var selectedFilter = "All"
    private var searchQuery = ""

    private var totalApplications = 0
    private var totalOffers = 0
    private lateinit var viewModel: ApplicationViewModel
    private lateinit var applicationAdapter: ApplicationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var allApplicationList = listOf<ApplicationEntity>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[ApplicationViewModel::class.java]


        applicationAdapter = ApplicationAdapter(
            onItemClick = { application ->
                val bundle = Bundle().apply {
                    putInt("applicationId", application.id)
                }

                findNavController().navigate(
                    R.id.editApplicationFragment,
                    bundle
                )
            },
            onFavouriteClick = { application ->
                viewModel.updateFavourite(
                    application.id,
                    !application.isFavourite
                )
            }
        )

        //dataList
        binding.rvApplications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = applicationAdapter
        }

        //delete
        swipeToDelete()

        //edit
        viewModel.allApplications.observe(viewLifecycleOwner) { list ->
            allApplicationList = list
            applyFilters()
            updateNextDeadline(list)
        }

        viewModel.totalApplications.observe(viewLifecycleOwner) {
            totalApplications = it
            binding.tvTotalCount.text = "$it\nTotal"
//            updateSuccessRate(totalApplications, totalOffers)
        }

        viewModel.offerCount.observe(viewLifecycleOwner) {
            totalOffers = it
            binding.tvOfferCount.text = "$it\nOffers"
//            updateSuccessRate(totalApplications, totalOffers)
        }

        viewModel.pendingCount.observe(viewLifecycleOwner) {
            binding.tvPendingCount.text = "$it\nPending"
        }

        viewModel.rejectedCount.observe(viewLifecycleOwner) {
            binding.tvRejectedCount.text = "$it\nRejected"
        }
        viewModel.favouriteCount.observe(viewLifecycleOwner) {
            binding.tvFavouriteCount.text = "$it\nFavourite"
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                applyFilters()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.addApplicationFragment)
        }
        selectChip(binding.chipAll)
        chipGroup()

    }

    fun chipGroup() {
        binding.chipAll.setOnClickListener {
            selectedFilter = "All"
            selectChip(binding.chipAll)
            applyFilters()
        }

        binding.chipPending.setOnClickListener {
            selectedFilter = "Pending"
            selectChip(binding.chipPending)
            applyFilters()
        }

        binding.chipApplied.setOnClickListener {
            selectedFilter = "Applied"
            selectChip(binding.chipApplied)
            applyFilters()
        }

        binding.chipOffer.setOnClickListener {
            selectedFilter = "Offer"
            selectChip(binding.chipOffer)
            applyFilters()
        }

        binding.chipRejected.setOnClickListener {
            selectedFilter = "Rejected"
            selectChip(binding.chipRejected)
            applyFilters()
        }

        binding.chipFavourite.setOnClickListener {
            selectedFilter = "Favourite"
            selectChip(binding.chipFavourite)
            applyFilters()
        }

    }

    private fun updateList(list: List<ApplicationEntity>) {
        applicationAdapter.submitList(list.toList())

        if (list.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvApplications.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvApplications.visibility = View.VISIBLE
        }
    }

    private fun swipeToDelete() {
        val swipeToDelete = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val deletedApplication =
                    applicationAdapter.getApplicationAt(viewHolder.adapterPosition)

                viewModel.delete(deletedApplication)

                Snackbar.make(binding.root, "Application deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        viewModel.insert(deletedApplication)
                    }
                    .show()
            }
        }

        ItemTouchHelper(swipeToDelete).attachToRecyclerView(binding.rvApplications)
    }

    private fun applyFilters() {
        var filteredList = allApplicationList

        if (searchQuery.isNotEmpty()) {
            filteredList = filteredList.filter {
                it.universityName.contains(searchQuery, ignoreCase = true) ||
                        it.courseName.contains(searchQuery, ignoreCase = true)
            }
        }

        filteredList = when (selectedFilter) {
            "Pending" -> filteredList.filter {
                it.status == "Draft" ||
                        it.status == "Applied" ||
                        it.status == "CAS Received" ||
                        it.status == "Visa Applied"
            }

            "Applied" -> filteredList.filter {
                it.status == "Applied"
            }

            "Offer" -> filteredList.filter {
                it.status == "Offer Received" ||
                        it.status == "Visa Approved"
            }

            "Rejected" -> filteredList.filter {
                it.status == "Rejected"
            }

            "Favourite" -> filteredList.filter {
                it.isFavourite
            }

            else -> filteredList
        }
        filteredList = filteredList.sortedBy {
            it.deadline
        }
        updateList(filteredList)
    }

    private fun selectChip(selectedChip: Chip) {

        val chips = listOf(
            binding.chipAll,
            binding.chipPending,
            binding.chipApplied,
            binding.chipOffer,
            binding.chipRejected,
            binding.chipFavourite
        )

        chips.forEach { chip ->
            if (chip == selectedChip) {
                chip.chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#2563EB"))
                chip.setTextColor(Color.WHITE)
                chip.chipStrokeColor = ColorStateList.valueOf(Color.parseColor("#2563EB"))
                chip.chipStrokeWidth = 2f
            } else {
                chip.chipBackgroundColor = ColorStateList.valueOf(Color.WHITE)
                chip.setTextColor(Color.parseColor("#374151"))
                chip.chipStrokeColor = ColorStateList.valueOf(Color.parseColor("#D1D5DB"))
                chip.chipStrokeWidth = 2f
            }
        }
    }

    private fun updateSuccessRate(total: Int, offers: Int) {
        val rate = if (total == 0) 0 else (offers * 100) / total
//        binding.tvSuccessRate.text = "$rate%"
//        binding.progressSuccess.progress = rate
    }

    private fun updateNextDeadline(list: List<ApplicationEntity>) {
        val upcoming = list
            .filter { it.deadline >= System.currentTimeMillis() }
            .minByOrNull { it.deadline }

        if (upcoming == null) {
            binding.tvNextDeadline.text = "No upcoming deadlines"
        } else {
            val daysLeft = DateUtils.getDaysLeft(upcoming.deadline)

            val deadlineText = when (daysLeft) {
                0L -> "Today"
                1L -> "Tomorrow"
                else -> "$daysLeft days left"
            }

            binding.tvNextDeadline.text =
                "${upcoming.universityName} • $deadlineText"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}