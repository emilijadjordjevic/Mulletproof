package com.example.start

import android.Manifest
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.location.Location
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.location.CurrentLocationRequest
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope

// Google Location Services
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

// Glide za slike
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.start.shared.api.RetrofitInstance

// Osmdroid mape
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Retrofit i Coroutines
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

class MapeActivity : AppCompatActivity() {
    private lateinit var map: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(this, getSharedPreferences("osm_pref", MODE_PRIVATE))
        setContentView(R.layout.activity_mape)

        map = findViewById(R.id.mapView)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.setHorizontalMapRepetitionEnabled(false)
        map.setVerticalMapRepetitionEnabled(false)
        map.setMultiTouchControls(true)
        map.controller.setZoom(4.0)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        checkLocationPermissions()
    }

    private fun checkLocationPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            checkGPSSettings()
        } else {
            ActivityCompat.requestPermissions(this, permissions, 100)
        }
    }

    private fun checkGPSSettings() {
        // Kreiramo zahtev za lokaciju visokog prioriteta
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()

        val builder = LocationSettingsRequest.Builder().addLocationRequest(locationRequest)
        val client: SettingsClient = LocationServices.getSettingsClient(this)
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            // GPS je uključen, tražimo koordinate
            getCurrentLocation()
        }

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                try {
                    // OVO POKREĆE PROZORČIĆ
                    exception.startResolutionForResult(this, 200)
                } catch (sendEx: Exception) {
                    Log.e("tagmape", "Greška pri otvaranju dijaloga: ${sendEx.message}")
                }
            }
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 200) {
            if (resultCode == RESULT_OK) {
                Log.d("tagmape", "GPS uključen preko dijaloga, osvežavam lokaciju...")
                getCurrentLocation()
            } else {
                Log.e("tagmape", "Korisnik je odbio uključivanje GPS-a.")
            }
        }
    }
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                updateMapToPosition(location)
            } else {
                val currentLocRequest = CurrentLocationRequest.Builder()
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .build()

                fusedLocationClient.getCurrentLocation(currentLocRequest, null)
                    .addOnSuccessListener { curLocation ->
                        curLocation?.let { updateMapToPosition(it) }
                            ?: Log.e("tagmape", "Lokacija je i dalje null. Proveri GPS.")
                    }
            }
        }
    }

    private fun updateMapToPosition(location: Location) {
        Log.d("tagmape", "Uspesno ucitana lokacija: ${location.latitude}, ${location.longitude}")
        val myPoint = GeoPoint(location.latitude, location.longitude)

        setupMap(myPoint)

        fetchUsersFromApi(10000, 20)
    }

    private fun fetchUsersFromApi(radius: Int, limit: Int) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getNearbyUsers(radius, limit)
                if (response.isSuccessful) {
                    val users = response.body() ?: emptyList()
                    updateMapWithUsers(users)
                }
            } catch (e: Exception) {
                Log.e("MAP_API", "Greška: ${e.message}")
            }
        }
    }
    private fun setupMap(center: GeoPoint) {
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setBuiltInZoomControls(false)
        map.setMultiTouchControls(true)

        map.setHorizontalMapRepetitionEnabled(false)
        map.setVerticalMapRepetitionEnabled(false)

        map.controller.setZoom(15.0)
        map.controller.setCenter(center)
    }

    private fun updateMapWithUsers(users: List<NearbyUser>) {
        map.overlays.clear() // Očisti stare markere

        users.forEach { user ->
            val userPoint = GeoPoint(user.lat, user.lon)
            val marker = Marker(map)
            marker.position = userPoint
            marker.title = "${user.firstName} ${user.lastName}"

            // Postavljanje custom ikonice sa slikom
            loadMarkerIconWithGlide(marker, user.profileImageUrl)

            marker.setOnMarkerClickListener { _, _ ->
                updateUserCard(user)
                true
            }
            map.overlays.add(marker)
        }
        map.invalidate() // Osveži prikaz mape
    }

    private fun loadMarkerIconWithGlide(marker: Marker, url: String?) {
        // Koristimo Glide da učitamo sliku i pretvorimo je u krug za mapu
        Glide.with(this)
            .asBitmap()
            .load(url ?: R.drawable.user_image)
            .circleCrop()
            .override(100, 100) // Veličina markera na mapi
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    marker.icon = BitmapDrawable(resources, resource)
                    map.invalidate()
                }
                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    private fun updateUserCard(user: NearbyUser) {
        findViewById<TextView>(R.id.tvUserName).text = "${user.firstName} ${user.lastName}"
        findViewById<TextView>(R.id.tvDistance).text = String.format("%.1f km", user.distanceMeters / 1000.0)

        val profileImg = findViewById<ImageView>(R.id.profileImg)
        Glide.with(this).load(user.profileImageUrl).circleCrop().into(profileImg)

    }
}