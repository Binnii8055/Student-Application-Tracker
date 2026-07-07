package com.binal.studenttracker.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.databinding.ItemApplicationBinding
import com.binal.studenttracker.utils.DateUtils
import com.binal.studenttracker.utils.DateUtils.getDeadlineStatus

class ApplicationAdapter(
    private val onItemClick: (ApplicationEntity) -> Unit,
    private val onFavouriteClick: (ApplicationEntity) -> Unit
) : RecyclerView.Adapter<ApplicationAdapter.ApplicationViewHolder>() {

    private var applicationList = listOf<ApplicationEntity>()

    inner class ApplicationViewHolder(val binding: ItemApplicationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicationViewHolder {

        val binding = ItemApplicationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ApplicationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ApplicationViewHolder, position: Int) {

        val application = applicationList[position]
        /*val statusColor = when (application.status) {
            "Draft" -> "#F59E0B"
            "Applied" -> "#2563EB"
            "Offer Received" -> "#16A34A"
            "CAS Received" -> "#7C3AED"
            "Visa Applied" -> "#EA580C"
            "Visa Approved" -> "#059669"
            "Rejected" -> "#DC2626"
            else -> "#6B7280"
        }*/
        holder.binding.apply {

            tvUniversity.text = application.universityName
            tvCourse.text = application.courseName
            tvIntake.text = "Intake: ${application.intake}"
//            tvStatus.text = application.status
            tvStatus.text = when (application.status) {
                "Draft" -> "🟡 Draft"
                "Applied" -> "🔵 Applied"
                "Offer Received" -> "🟢 Offer"
                "CAS Received" -> "🟣 CAS"
                "Visa Applied" -> "🟠 Visa Applied"
                "Visa Approved" -> "✅ Visa Approved"
                "Rejected" -> "🔴 Rejected"
                else -> application.status
            }


            val daysLeft = DateUtils.getDaysLeft(application.deadline)
            when {
                daysLeft < 0 -> {
                    tvDaysLeft.text = "Expired"
                    tvDaysLeft.setTextColor(Color.parseColor("#6B7280"))
                }

                daysLeft == 0L -> {
                    tvDaysLeft.text = "Today"
                    tvDaysLeft.setTextColor(Color.parseColor("#DC2626"))
                }

                daysLeft == 1L -> {
                    tvDaysLeft.text = "Tomorrow"
                    tvDaysLeft.setTextColor(Color.parseColor("#F97316"))
                }

                daysLeft <= 7 -> {
                    tvDaysLeft.text = "$daysLeft days left"
                    tvDaysLeft.setTextColor(Color.parseColor("#DC2626"))
                }

                daysLeft <= 30 -> {
                    tvDaysLeft.text = "$daysLeft days left"
                    tvDaysLeft.setTextColor(Color.parseColor("#F97316"))
                }

                else -> {
                    tvDaysLeft.text = "$daysLeft days left"
                    tvDaysLeft.setTextColor(Color.parseColor("#16A34A"))
                }
            }


            /*tvDeadline.text = "Deadline: ${DateUtils.formatDate(application.deadline)}"
            tvDeadline.text = getDeadlineStatus(application.deadline)


            when {
                daysLeft < 0 -> {
                    holder.binding.tvDeadline.text = "Deadline passed"
                    holder.binding.tvDeadline.setBackgroundColor(Color.parseColor("#6B7280"))
                }

                daysLeft <= 7 -> {
                    holder.binding.tvDeadline.text = "$daysLeft days left"
                    holder.binding.tvDeadline.setBackgroundColor(Color.parseColor("#DC2626"))
                }

                daysLeft <= 30 -> {
                    holder.binding.tvDeadline.text = "$daysLeft days left"
                    holder.binding.tvDeadline.setBackgroundColor(Color.parseColor("#F97316"))
                }

                else -> {
                    holder.binding.tvDeadline.text = "$daysLeft days left"
                    holder.binding.tvDeadline.setBackgroundColor(Color.parseColor("#16A34A"))
                }
            }*/


//            tvFavourite.text = if (application.isFavourite) "★" else "☆"
            holder.binding.tvFavourite.apply {
                text = if (application.isFavourite) "★" else "☆"

                setTextColor(
                    if (application.isFavourite)
                        Color.parseColor("#FFC107") // Gold
                    else
                        Color.parseColor("#D1D5DB") // Light Gray
                )
            }
            tvFavourite.setOnClickListener {
                onFavouriteClick(application)
            }

//            tvStatus.setTextColor(Color.WHITE)
//            tvStatus.setBackgroundColor(Color.parseColor(statusColor))

            root.setOnClickListener {
                onItemClick(application)
            }
        }


    }


    override fun getItemCount(): Int = applicationList.size

    fun submitList(list: List<ApplicationEntity>) {
        applicationList = list.toList()
        notifyDataSetChanged()
    }

    fun getApplicationAt(position: Int): ApplicationEntity {
        return applicationList[position]
    }

    private fun getDaysLeft(deadline: Long): Long {
        val diff = deadline - System.currentTimeMillis()
        return diff / (1000 * 60 * 60 * 24)
    }

}