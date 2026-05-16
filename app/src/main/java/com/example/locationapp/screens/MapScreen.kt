package com.example.locationapp

import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import timber.log.Timber

@Composable
fun MapScreen(
    context: Context,
    mapViewModel: MapViewModel
) {

    val posicionInicial = rememberSaveable {
        LatLng(-18.006278, -70.226729)
    }

    val markerState = rememberMarkerState(
        position = posicionInicial
    )

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            posicionInicial,
            10f
        )
    }

    val properties by remember {
        mutableStateOf(
            MapProperties(
                mapType = MapType.SATELLITE,
                isMyLocationEnabled = true
            )
        )
    }

    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = true
            )
        )
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val userLocation by mapViewModel.userLocation

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {

                mapViewModel.fetchUserLocation(
                    context,
                    fusedLocationClient
                )

            } else {

                Timber.e("Permiso denegado")
            }
        }

    LaunchedEffect(Unit) {

        when (
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {

            PackageManager.PERMISSION_GRANTED -> {

                mapViewModel.fetchUserLocation(
                    context,
                    fusedLocationClient
                )
            }

            else -> {

                permissionLauncher.launch(
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        }
    }

    LaunchedEffect(userLocation) {

        userLocation?.let {

            markerState.position = it

            cameraPositionState.position =
                CameraPosition.fromLatLngZoom(
                    it,
                    17f
                )
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        properties = properties,
        uiSettings = uiSettings,
        cameraPositionState = cameraPositionState,

        onMapLongClick = { latLng ->

            markerState.position = latLng
        }
    ) {

        Marker(
            state = markerState,
            title = "Mi Universidad"
        )
    }
}