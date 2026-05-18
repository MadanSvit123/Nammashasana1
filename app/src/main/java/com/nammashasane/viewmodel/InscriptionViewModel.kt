package com.nammashasane.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.nammashasane.data.InscriptionRepository
import com.nammashasane.model.Inscription

class InscriptionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InscriptionRepository(application)

    private val _inscriptions = MutableLiveData<List<Inscription>>()
    val inscriptions: LiveData<List<Inscription>> = _inscriptions

    private val _selectedInscription = MutableLiveData<Inscription?>()
    val selectedInscription: LiveData<Inscription?> = _selectedInscription

    private val _nearbyInscriptions = MutableLiveData<List<Inscription>>()
    val nearbyInscriptions: LiveData<List<Inscription>> = _nearbyInscriptions

    private val _searchResults = MutableLiveData<List<Inscription>>()
    val searchResults: LiveData<List<Inscription>> = _searchResults

    init {
        loadAllInscriptions()
    }

    fun loadAllInscriptions() {
        _inscriptions.value = repository.getAllInscriptions()
    }

    fun selectInscription(id: String) {
        _selectedInscription.value = repository.getInscriptionById(id)
    }

    fun findNearbyInscriptions(lat: Double, lng: Double, radiusKm: Double = 50.0) {
        _nearbyInscriptions.value = repository.getNearbyInscriptions(lat, lng, radiusKm)
    }

    fun search(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
        } else {
            _searchResults.value = repository.searchInscriptions(query)
        }
    }

    fun getInscriptionById(id: String): Inscription? {
        return repository.getInscriptionById(id)
    }
}
