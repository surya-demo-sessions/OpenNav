
package com.opennav.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.annotations.MarkerOptions

class MainActivity : Activity() {

    private lateinit var mapView: MapView
    private var navigationMap: MapLibreMap? = null

    private val locationRequestCode = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)

        val root = FrameLayout(this)

        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)

        root.addView(
            mapView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val title = TextView(this).apply {
            text = "OPENNAV"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(28, 18, 28, 18)
            setBackgroundColor(Color.rgb(25, 40, 55))
            elevation = 12f
        }

        val titleParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            topMargin = 40
        }

        root.addView(title, titleParams)

        setContentView(root)

        mapView.getMapAsync { map ->
            navigationMap = map

            map.setStyle(
                Style.Builder().fromUri(
                    "https://demotiles.maplibre.org/style.json"
                )
            ) {
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(17.3850, 78.4867))
                    .zoom(12.0)
                    .build()

                checkLocationPermission()
            }
        }
    }

    private fun checkLocationPermission() {
        if (
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                locationRequestCode
            )
        } else {
            showCurrentLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == locationRequestCode &&
            grantResults.any {
                it == PackageManager.PERMISSION_GRANTED
            }
        ) {
            showCurrentLocation()
        }
    }

    private fun showCurrentLocation() {
        if (
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        try {
            val location = locationManager
                .getProviders(true)
                .mapNotNull {
                    locationManager.getLastKnownLocation(it)
                }
                .maxByOrNull { it.time }

            location?.let {
                val position = LatLng(it.latitude, it.longitude)

                navigationMap?.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title("Your location")
                )

                navigationMap?.animateCamera(
                    org.maplibre.android.camera.CameraUpdateFactory
                        .newLatLngZoom(position, 15.0)
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }
}
