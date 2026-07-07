package com.binal.studenttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.binal.studenttracker.data.database.AppDatabase
import com.binal.studenttracker.data.entity.ApplicationEntity
import com.binal.studenttracker.data.repository.ApplicationRepository
import kotlinx.coroutines.launch

class ApplicationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ApplicationRepository
    val allApplications: LiveData<List<ApplicationEntity>>
    val totalApplications: LiveData<Int>
    val offerCount: LiveData<Int>
    val pendingCount: LiveData<Int>
    val rejectedCount: LiveData<Int>
    val favouriteCount: LiveData<Int>

    init {
        val dao = AppDatabase.getDatabase(application).applicationDao()
        repository = ApplicationRepository(dao)
        allApplications = repository.allApplications
        totalApplications = repository.getTotalApplications()
        offerCount = repository.getOfferCount()
        pendingCount = repository.getPendingCount()
        rejectedCount = repository.getRejectedCount()
        favouriteCount = repository.getFavouriteCount()
    }

    suspend fun getApplicationByIdOnce(id: Int): ApplicationEntity? {
        return repository.getApplicationByIdOnce(id)
    }

    fun insert(application: ApplicationEntity) = viewModelScope.launch {
        repository.insert(application)
    }

    fun update(application: ApplicationEntity) = viewModelScope.launch {
        repository.update(application)
    }

    fun delete(application: ApplicationEntity) = viewModelScope.launch {
        repository.delete(application)
    }

    fun getApplicationById(id: Int): LiveData<ApplicationEntity> {
        return repository.getApplicationById(id)
    }

    fun searchApplications(query: String): LiveData<List<ApplicationEntity>> {
        return repository.searchApplications(query)
    }

    fun filterByStatus(status: String): LiveData<List<ApplicationEntity>> {
        return repository.filterByStatus(status)
    }

    fun filterPendingApplications(): LiveData<List<ApplicationEntity>> {
        return repository.filterPendingApplications()
    }

    fun filterOfferApplications(): LiveData<List<ApplicationEntity>> {
        return repository.filterOfferApplications()
    }

    fun updateFavourite(id: Int, isFavourite: Boolean) = viewModelScope.launch {
        repository.updateFavourite(id, isFavourite)
    }
}