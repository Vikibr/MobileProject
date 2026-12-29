package com.example.hw1_spaceship_game.ui.highscores

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.hw1_spaceship_game.R
import com.example.hw1_spaceship_game.data.HighScoreEntity
import com.example.hw1_spaceship_game.utilities.SignalManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MapFragment : Fragment(), OnMapReadyCallback {

    private val viewModel: HighScoresViewModel by activityViewModels()
    private var googleMap: GoogleMap? = null
    private val markerMap = mutableMapOf<Long, Marker>()
    private var previousSelectedId: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true

        // Marker click listener for bi-directional table selection
        map.setOnMarkerClickListener { marker ->
            val scoreId = markerMap.entries.firstOrNull { it.value == marker }?.key
            if (scoreId != null) {
                val score = viewModel.top10Scores.value.firstOrNull { it.id == scoreId }
                if (score != null) {
                    viewModel.selectScore(score)
                }
            }
            false
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.top10Scores.collect { scores ->
                updateMapMarkers(scores)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedScore.collect { selected ->
                highlightSelectedMarker(selected)
            }
        }
    }

    private fun updateMapMarkers(scores: List<HighScoreEntity>) {
        val map = googleMap ?: return
        map.clear()
        markerMap.clear()
        previousSelectedId = null

        val dateFormat = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())

        for (score in scores) {
            val lat = score.latitude
            val lon = score.longitude
            if (lat != null && lon != null) {
                val position = LatLng(lat, lon)
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title("${score.playerName} - ${score.score} pts")
                        .snippet("Achieved: ${dateFormat.format(Date(score.timestamp))}")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN))
                )
                if (marker != null) {
                    markerMap[score.id] = marker
                }
            }
        }

        val currentSelected = viewModel.selectedScore.value
        if (currentSelected != null) {
            highlightSelectedMarker(currentSelected)
        }
    }

    private fun highlightSelectedMarker(score: HighScoreEntity?) {
        val map = googleMap ?: return
        val record = score ?: return

        // Restore previous marker's cyan appearance
        previousSelectedId?.let { prevId ->
            markerMap[prevId]?.apply {
                setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN))
                zIndex = 0.0f
            }
        }

        val lat = record.latitude
        val lon = record.longitude

        if (lat != null && lon != null) {
            val position = LatLng(lat, lon)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 12f))

            val marker = markerMap[record.id]
            if (marker != null) {
                // Highlight selected marker in RED with top z-index
                marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                marker.zIndex = 1.0f
                marker.showInfoWindow()
            }
            previousSelectedId = record.id
        } else {
            SignalManager.getInstance().toast("No location recorded for this score")
            previousSelectedId = null
        }
    }
}
