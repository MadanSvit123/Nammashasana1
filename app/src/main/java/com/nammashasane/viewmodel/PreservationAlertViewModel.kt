package com.nammashasane.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.nammashasane.data.PreservationAlertRepository
import com.nammashasane.model.PreservationAlert

class PreservationAlertViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreservationAlertRepository(application)

    private val _alerts = MutableLiveData<List<PreservationAlert>>()
    val alerts: LiveData<List<PreservationAlert>> = _alerts

    private val _submitStatus = MutableLiveData<Boolean>()
    val submitStatus: LiveData<Boolean> = _submitStatus

    fun submitAlert(alert: PreservationAlert) {
        repository.saveAlert(alert)
        _submitStatus.value = true
        loadAlerts()
    }

    fun loadAlerts() {
        _alerts.value = repository.getAllAlerts()
    }

    fun clearStatus() {
        _submitStatus.value = false
    }
}
