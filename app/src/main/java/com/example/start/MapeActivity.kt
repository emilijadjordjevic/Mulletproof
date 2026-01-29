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
import android.widget.ProgressBar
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
import com.example.start.shared.data_classes.dtos.NearbyUser
import com.example.start.shared.utils.LocaleManager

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
        LocaleManager.applySavedLocale(this)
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
            getCurrentLocation()
        }

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                try {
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
        findViewById<ProgressBar>(R.id.loader).visibility = android.view.View.VISIBLE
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
        Log.d("tagmape", "1. updateMapToPosition pozvan")
        val myPoint = GeoPoint(location.latitude, location.longitude)
        setupMap(myPoint)

        lifecycleScope.launch {
            try {
                Log.d("tagmape", "2. Saljem lokaciju na /me/location...")

                val requestBody = com.example.start.shared.data_classes.dtos.LocationRequest(
                    lat = location.latitude,
                    lon = location.longitude,
                    accuracyMeters = location.accuracy.toDouble(),
                    source = "Gps",
                    isVisible = true
                )

                val updateResponse = RetrofitInstance.api.updateMyLocation(requestBody)

                Log.d("tagmape", "3. Odgovor od /me/location: Code ${updateResponse.code()}")

                if (updateResponse.isSuccessful) {
                    fetchUsersFromApiDirectly(3000, 20)
                } else {
                    Log.e("tagmape", "Greška ${updateResponse.code()}: ${updateResponse.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("tagmape", "Greška u komunikaciji: ${e.message}")
            }
        }
    }

    private suspend fun fetchUsersFromApiDirectly(radius: Int, limit: Int) {
        Log.d("tagmape", "4. fetchUsers krece...")

        val loader = findViewById<ProgressBar>(R.id.loader)
        val bottomContainer = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.bottomContainer)
        val tvUserCount = findViewById<TextView>(R.id.tvUserCount)
        val tvInfoTitle = findViewById<TextView>(R.id.tvInfoTitle)

        try {
            val response = RetrofitInstance.api.getNearbyUsers(radius, limit)
            Log.d("tagmape", "5. Nearby users odgovor: ${response.body()}")

            if (response.isSuccessful) {
                val users = response.body() ?: emptyList()
                Log.d("tagmape", "6. Broj korisnika: ${users.size}")
                users.forEach { user ->
                    Log.d("korinsik", "Korisnik: ${user.firstName}, Fakultet: ${user.facultyName}")
                }
                loader.visibility = android.view.View.GONE

                if (users.isNotEmpty()) {
                    bottomContainer.visibility = android.view.View.VISIBLE

                    tvUserCount.text = "${users.size} " + getString(R.string.korisnici_u_blizini)
//                    tvInfoTitle.text = "Korisnici u radijusu od ${radius / 1000} km"
                    tvInfoTitle.text = getString(R.string.radijus_3km)

                    updateMapWithUsers(users)
                    updateUserCard(users[0])
                } else {
                    tvUserCount.text = "0 " + getString(R.string.korisnici_u_blizini)
                    bottomContainer.visibility = android.view.View.GONE
                }
            }
        } catch (e: Exception) {
            loader.visibility = android.view.View.GONE
            bottomContainer.visibility = android.view.View.GONE
            Log.e("tagmape", "Greška u fetchUsers: ${e.message}")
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
        map.overlays.clear()
        val customInfoWindow = CustomInfoWindow(map)

        users.forEach { user ->
            val userPoint = GeoPoint(user.lat, user.lon)
            val marker = org.osmdroid.views.overlay.Marker(map)
            marker.position = userPoint

            marker.title = "${user.firstName} ${user.lastName}"

            marker.infoWindow = customInfoWindow

            marker.setInfoWindowAnchor(0.5f, 0.0f)

            loadMarkerIconWithGlide(marker, user.profileImageUrl)

            marker.setOnMarkerClickListener { m, _ ->
                m.showInfoWindow()
                updateUserCard(user)
                true
            }
            map.overlays.add(marker)
        }
        map.invalidate()
    }

    private fun loadMarkerIconWithGlide(marker: Marker, url: String?) {
        val fullUrl = if (!url.isNullOrEmpty()) {
            "${RetrofitInstance.BASE_URL}$url"
        } else {
            null
        }

        Log.d("tagmape", "Učitavam sliku za marker: $fullUrl")

        Glide.with(this)
            .asBitmap()
            .load(fullUrl ?: R.drawable.user_image)
            .circleCrop()
            .override(120, 120)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {

                    marker.icon = BitmapDrawable(resources, resource)
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    map.invalidate()
                }
                override fun onLoadCleared(placeholder: Drawable?) {}

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    super.onLoadFailed(errorDrawable)
                    Log.e("tagmape", "Glide nije uspeo da učita sliku sa: $fullUrl")
                }
            })
    }

    private fun updateUserCard(user: NearbyUser) {
        val tvName = findViewById<TextView>(R.id.tvUserName)
        val tvDistance = findViewById<TextView>(R.id.tvDistance)
        val profileImg = findViewById<ImageView>(R.id.profileImg)
        val tvFaculty = findViewById<TextView>(R.id.tvFaculty)
        val tvCity = findViewById<TextView>(R.id.tvCity)

        tvName.text = "${user.firstName} ${user.lastName}"
        tvFaculty.text = "${user.facultyName}"
        tvCity.text = "${user.city}"
        Log.d("faks", "Pokušavam da upišem u karticu: ${user.facultyName}")
        val distKm = user.distanceMeters / 1000.0
        tvDistance.text = String.format("%.1f km", distKm)

        val fullUrl = if (!user.profileImageUrl.isNullOrEmpty()) {
            "${RetrofitInstance.BASE_URL}${user.profileImageUrl}"
        } else {
            null
        }

        Glide.with(this)
            .load(fullUrl)
            .placeholder(R.drawable.user_image)
            .error(R.drawable.user_image)
            .circleCrop()
            .into(profileImg)
    }
}