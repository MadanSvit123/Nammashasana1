package com.nammashasane.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.google.android.gms.location.*
import com.nammashasane.R
import com.nammashasane.databinding.FragmentMapBinding
import com.nammashasane.model.Inscription
import com.nammashasane.ui.story.StoryActivity
import com.nammashasane.viewmodel.InscriptionViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.io.File

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InscriptionViewModel by activityViewModels()
    private lateinit var mapView: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var currentLocation: GeoPoint? = null
    private val LOCATION_PERMISSION_REQUEST = 1001

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize OSMDroid
        Configuration.getInstance().load(requireContext(), requireActivity().getPreferences(0))
        Configuration.getInstance().osmdroidBasePath = File(requireContext().cacheDir, "osmdroid")
        Configuration.getInstance().osmdroidTileCache = File(requireContext().cacheDir, "osmdroid/tiles")

        mapView = binding.mapView
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(12.0)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        setupLocationCallback()
        checkLocationPermission()

        // Observe inscriptions
        viewModel.inscriptions.observe(viewLifecycleOwner, Observer { inscriptions ->
            addInscriptionMarkers(inscriptions)
        })

        binding.btnMyLocation.setOnClickListener {
            currentLocation?.let { loc ->
                mapView.controller.animateTo(loc)
                mapView.controller.setZoom(15.0)
            }
        }

        binding.btnListView.setOnClickListener {
            showInscriptionList()
        }
    }

    private fun setupLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    currentLocation = GeoPoint(location.latitude, location.longitude)
                    updateLocationOverlay()
                    viewModel.findNearbyInscriptions(location.latitude, location.longitude, 100.0)
                }
            }
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                startLocationUpdates()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
            }
            else -> {
                requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
            }
        }
    }

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 10000L
        ).build()

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())

        // Add my location overlay
        val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(requireContext()), mapView)
        locationOverlay.enableMyLocation()
        mapView.overlays.add(locationOverlay)

        // Get last known location
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                currentLocation = GeoPoint(it.latitude, it.longitude)
                mapView.controller.setCenter(currentLocation)
                viewModel.findNearbyInscriptions(it.latitude, it.longitude, 100.0)
            }
        }
    }

    private fun addInscriptionMarkers(inscriptions: List<Inscription>) {
        // Clear existing markers except location overlay
        val toRemove = mapView.overlays.filterIsInstance<Marker>()
        mapView.overlays.removeAll(toRemove)

        inscriptions.forEach { inscription ->
            val marker = Marker(mapView)
            val point = GeoPoint(inscription.latitude, inscription.longitude)
            marker.position = point
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = inscription.title
            marker.snippet = "${inscription.dynasty} | ${inscription.date}\n${inscription.location}"

            // Set custom icon based on status
            val iconRes = if (inscription.isFound) R.drawable.ic_check else R.drawable.ic_warning
            marker.icon = ContextCompat.getDrawable(requireContext(), iconRes)

            marker.setOnMarkerClickListener { _, _ ->
                showInscriptionBottomSheet(inscription)
                true
            }

            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    private fun showInscriptionBottomSheet(inscription: Inscription) {
        val bottomSheet = InscriptionBottomSheet.newInstance(inscription)
        bottomSheet.show(parentFragmentManager, "inscription_sheet")
    }

    private fun showInscriptionList() {
        val listFragment = InscriptionListFragment()
        listFragment.show(parentFragmentManager, "list_sheet")
    }

    private fun updateLocationOverlay() {
        mapView.invalidate()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
