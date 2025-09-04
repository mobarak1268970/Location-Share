package com.example.locationshare

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var firestoreViewModel: FirestoreViewModel

    private var focusLat: Double? = null
    private var focusLng: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        firestoreViewModel = ViewModelProvider(this).get(FirestoreViewModel::class.java)

        // Get passed coordinates (if any)
        focusLat = intent.getDoubleExtra("latitude", Double.NaN)
        focusLng = intent.getDoubleExtra("longitude", Double.NaN)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Add all user markers from Firestore
        firestoreViewModel.getAllUsers { userList ->
            for (user in userList) {
                val latLng = parseLocation(user.location)
                if (latLng != null) {
                    val markerOptions = MarkerOptions()
                        .position(latLng)
                        .title(user.displayName)
                    googleMap.addMarker(markerOptions)
                } else {
                    android.util.Log.w("MapsActivity", "Invalid location for user: ${user.location}")
                }
            }
        }

        // ✅ Focus and zoom if a location was passed
        if (focusLat != null && focusLng != null &&
            !focusLat!!.isNaN() && !focusLng!!.isNaN()
        ) {
            val targetLocation = LatLng(focusLat!!, focusLng!!)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(targetLocation, 15f))
            googleMap.addMarker(
                MarkerOptions().position(targetLocation).title("Selected Location")
            )
        }
    }

    private fun parseLocation(location: String): LatLng? {
        return try {
            if (!location.contains("Lat:") || !location.contains("Long:")) {
                return null
            }
            val latLngSplit = location.split(", ")
            val latitude = latLngSplit[0].substringAfter("Lat: ").toDoubleOrNull()
            val longitude = latLngSplit[1].substringAfter("Long: ").toDoubleOrNull()

            if (latitude != null && longitude != null) {
                LatLng(latitude, longitude)
            } else null
        } catch (e: Exception) {
            null
        }
    }
}