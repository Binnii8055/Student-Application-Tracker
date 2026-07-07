package com.binal.studenttracker.data.repository

import androidx.lifecycle.LiveData
import com.binal.studenttracker.data.dao.ApplicationDao
import com.binal.studenttracker.data.entity.ApplicationEntity

class ApplicationRepository(private val applicationDao: ApplicationDao) {
    val allApplications: LiveData<List<ApplicationEntity>> = applicationDao.getAllApplications()

    suspend fun insert(application: ApplicationEntity) {
        applicationDao.insertApplication(application)
    }

    suspend fun update(application: ApplicationEntity) {
        applicationDao.updateApplication(application)
    }

    suspend fun updateFavourite(id: Int, isFavourite: Boolean) {
        applicationDao.updateFavourite(id, isFavourite)
    }

    fun getFavouriteCount(): LiveData<Int> {
        return applicationDao.getFavouriteCount()
    }

    fun filterPendingApplications(): LiveData<List<ApplicationEntity>> {
        return applicationDao.filterPendingApplications()
    }

    fun filterOfferApplications(): LiveData<List<ApplicationEntity>> {
        return applicationDao.filterOfferApplications()
    }

    suspend fun delete(application: ApplicationEntity) {
        applicationDao.deleteApplication(application)
    }

    fun getApplicationById(id: Int): LiveData<ApplicationEntity> {
        return applicationDao.getApplicationById(id)
    }

    suspend fun getApplicationByIdOnce(id: Int): ApplicationEntity? {
        return applicationDao.getApplicationByIdOnce(id)
    }

    fun searchApplications(query: String): LiveData<List<ApplicationEntity>> {
        return applicationDao.searchApplications(query)
    }

    fun filterByStatus(status: String): LiveData<List<ApplicationEntity>> {
        return applicationDao.filterByStatus(status)
    }

    fun getFavouriteApplications(): LiveData<List<ApplicationEntity>> {
        return applicationDao.getFavouriteApplications()
    }

    fun getTotalApplications(): LiveData<Int> {
        return applicationDao.getTotalApplications()
    }

    fun getOfferCount(): LiveData<Int> {
        return applicationDao.getOfferCount()
    }

    fun getPendingCount(): LiveData<Int> {
        return applicationDao.getPendingCount()
    }

    fun getRejectedCount(): LiveData<Int> {
        return applicationDao.getRejectedCount()
    }
}