package com.nammashasane.ui.alert

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.*
import com.nammashasane.R
import com.nammashasane.databinding.ActivityAlertBinding
import com.nammashasane.model.PreservationAlert
import com.nammashasane.viewmodel.PreservationAlertViewModel
import java.util.*

class PreservationAlertActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlertBinding
    private lateinit var viewModel: PreservationAlertViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    private var selectedThreatType: String = "PHYSICAL_DAMAGE"

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[PreservationAlertViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupUI()
        checkLocationPermission()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        val threatTypes = arrayOf(
            getString(R.string.alert_type_damage),
            getString(R.string.alert_type_paint),
            getString(R.string.alert_type_demolition),
            getString(R.string.alert_type_neglect)
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, threatTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerThreatType.adapter = adapter

        binding.spinnerThreatType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedThreatType = when (position) {
                    0 -> "PHYSICAL_DAMAGE"
                    1 -> "PAINTED_OVER"
                    2 -> "DEMOLITION_THREAT"
                    else -> "NEGLECT"
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnSubmit.setOnClickListener {
            submitAlert()
        }

        binding.btnAttachPhoto.setOnClickListener {
            Toast.makeText(this, "Photo attachment coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocation()
            }
            else -> {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
            }
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                currentLatitude = it.latitude
                currentLongitude = it.longitude
                binding.tvLocationStatus.text = "Location captured: %.4f, %.4f".format(it.latitude, it.longitude)
            }
        }
    }

    private fun submitAlert() {
        val description = binding.etDescription.text.toString().trim()

        if (description.isEmpty()) {
            binding.etDescription.error = "Please describe the threat"
            return
        }

        val alert = PreservationAlert(
            id = UUID.randomUUID().toString(),
            inscriptionId = null,
            threatType = selectedThreatType,
            description = description,
            photoPath = null,
            latitude = currentLatitude,
            longitude = currentLongitude
        )

        viewModel.submitAlert(alert)
    }

    private fun observeViewModel() {
        viewModel.submitStatus.observe(this) { success ->
            if (success) {
                Toast.makeText(this, getString(R.string.alert_submitted), Toast.LENGTH_LONG).show()
                binding.etDescription.setText("")
                viewModel.clearStatus()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        }
    }
}
