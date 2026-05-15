package com.example.locationapp

import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat

import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun MapScreen(
    context: Context,
    mapViewModel: MapViewModel
) {

    val posicionInicial = rememberSaveable {
        LatLng(-17.9950077, -70.2398206)
    }

    val markerState = rememberMarkerState(position = posicionInicial)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(posicionInicial, 15f)
    }

    val properties by remember {
        mutableStateOf(MapProperties(mapType = MapType.SATELLITE))
    }

    val uiSettings by remember {
        mutableStateOf(MapUiSettings(zoomControlsEnabled = false))
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val userLocation by mapViewModel.userLocation

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->

        if (isGranted) {
            mapViewModel.fetchUserLocation(context, fusedLocationClient)
        }
    }

    // pedir permiso automático
    LaunchedEffect(Unit) {

        if (ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapViewModel.fetchUserLocation(context, fusedLocationClient)
        } else {
            permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // mover mapa al usuario
    LaunchedEffect(userLocation) {

        userLocation?.let {

            cameraPositionState.position =
                CameraPosition.fromLatLngZoom(it, 17f)

            markerState.position = it
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = properties,
        uiSettings = uiSettings,

        onMapLongClick = { latLng ->
            markerState.position = latLng
        }
    ) {

        Marker(
            state = markerState,
            title = "Ubicación"
        )
    }
}