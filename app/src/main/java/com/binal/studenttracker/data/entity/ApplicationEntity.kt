package com.binal.studenttracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true)

    val id: Int = 0,

    val universityName: String,

    val courseName: String,

    val intake: String,

    val deadline: Long,

    val status: String,

    val notes: String,

    val isFavourite: Boolean = false,

    val isOfferReceived: Boolean = false


) {
    fun getProgress(): Int {
        return when (status) {
            "Draft" -> 10
            "Applied" -> 25
            "Offer Received" -> 50
            "CAS Received" -> 70
            "Visa Applied" -> 85
            "Visa Approved" -> 100
            "Rejected" -> 0
            else -> 0
        }
    }
}
