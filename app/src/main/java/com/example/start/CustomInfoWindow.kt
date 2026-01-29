package com.example.start

import org.osmdroid.views.overlay.infowindow.InfoWindow
import org.osmdroid.views.MapView
import android.widget.TextView

class CustomInfoWindow(mapView: MapView) : InfoWindow(R.layout.custom_info_window, mapView) {
    override fun onOpen(item: Any?) {
        val marker = item as org.osmdroid.views.overlay.Marker
        val title = mView.findViewById<TextView>(R.id.bubble_title)
        title.text = marker.title

        closeAllInfoWindowsOn(mapView)


        mView.setOnClickListener { close() }
    }

    override fun onClose() {}
}