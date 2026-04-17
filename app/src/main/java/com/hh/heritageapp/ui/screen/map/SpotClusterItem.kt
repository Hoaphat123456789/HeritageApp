package com.hh.heritageapp.ui.screen.map

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem

class SpotClusterItem(
    val spot: ScenicSpot,
) : ClusterItem {

    override fun getPosition(): LatLng = LatLng(spot.latitude, spot.longitude)

    override fun getTitle(): String = spot.name

    override fun getSnippet(): String = spot.summary

    override fun getZIndex(): Float? = null
}
