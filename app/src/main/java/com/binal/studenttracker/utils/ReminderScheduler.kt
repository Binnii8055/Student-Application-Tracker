package com.binal.studenttracker.utils

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.worker.DeadlineReminderWorker
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    fun scheduleDeadlineReminder(
        context: Context,
        application: ApplicationEntity,
        daysBefore: Int
    ) {
        val triggerTime = application.deadline - TimeUnit.DAYS.toMillis(daysBefore.toLong())
        val delay = triggerTime - System.currentTimeMillis()

        if (delay <= 0) return

        val data = Data.Builder()
            .putString("university", application.universityName)
            .putString("course", application.courseName)
            .putInt("daysLeft", daysBefore)
            .build()

        val request = OneTimeWorkRequestBuilder<DeadlineReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

//    fun scheduleDeadlineReminder(
//        context: Context,
//        application: ApplicationEntity,
//        daysBefore: Int
//    ) {
//        val delay = 30L
//
//        val data = Data.Builder()
//            .putString("university", application.universityName)
//            .putInt("daysLeft", daysBefore)
//            .build()
//
//        val request = OneTimeWorkRequestBuilder<DeadlineReminderWorker>()
//            .setInitialDelay(delay, TimeUnit.SECONDS)
//            .setInputData(data)
//            .build()
//
//        WorkManager.getInstance(context).enqueue(request)
//    }
}