package com.binal.studenttracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.binal.studenttracker.data.entity.ApplicationEntity

@Dao
interface ApplicationDao {
    @Insert
    suspend fun insertApplication(application: ApplicationEntity)

    @Update
    suspend fun updateApplication(application: ApplicationEntity)

    @Delete
    suspend fun deleteApplication(application: ApplicationEntity)

    @Query("SELECT * FROM applications ORDER BY deadline ASC")
    fun getAllApplications(): LiveData<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE id = :id")
    fun getApplicationById(id: Int): LiveData<ApplicationEntity>

    @Query("SELECT * FROM applications WHERE id = :id LIMIT 1")
    suspend fun getApplicationByIdOnce(id: Int): ApplicationEntity?

    @Query(
        """SELECT * FROM applications
        WHERE universityName LIKE '%' || :query || '%'
        OR courseName LIKE '%' || :query || '%'
        ORDER BY deadline ASC"""
    )
    fun searchApplications(query: String): LiveData<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE status = :status ORDER BY deadline ASC")
    fun filterByStatus(status: String): LiveData<List<ApplicationEntity>>

    @Query(
        """SELECT * FROM applications 
    WHERE status IN ('Draft', 'Applied', 'CAS Received', 'Visa Applied')
    ORDER BY deadline ASC"""
    )
    fun filterPendingApplications(): LiveData<List<ApplicationEntity>>

    @Query(
        """SELECT * FROM applications 
    WHERE status IN ('Offer Received', 'Visa Approved')
    ORDER BY deadline ASC"""
    )
    fun filterOfferApplications(): LiveData<List<ApplicationEntity>>

    @Query("""
    SELECT COUNT(*) FROM applications 
    WHERE status IN ('Draft', 'Applied', 'CAS Received', 'Visa Applied')
""")
    fun getPendingCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE status = 'Rejected'")
    fun getRejectedCount(): LiveData<Int>

    @Query("SELECT * FROM applications WHERE isFavourite = 1 ORDER BY deadline ASC")
    fun getFavouriteApplications(): LiveData<List<ApplicationEntity>>

    @Query("SELECT COUNT(*) FROM applications")
    fun getTotalApplications(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE isOfferReceived = 1")
    fun getOfferCount(): LiveData<Int>

    @Query("UPDATE applications SET isFavourite = :isFavourite WHERE id = :id")
    suspend fun updateFavourite(id: Int, isFavourite: Boolean)

    @Query("SELECT COUNT(*) FROM applications WHERE isFavourite = 1")
    fun getFavouriteCount(): LiveData<Int>
}