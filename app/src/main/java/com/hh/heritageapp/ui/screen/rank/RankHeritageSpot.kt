package com.hh.heritageapp.ui.screen.rank

data class RankHeritageSpot(
    val id: String,
    val rank: Int,
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val streetViewSearchRadiusMeters: Int = 200,
    val note: String? = null,
    val spotAgeYears: Int = 100,
    val alternativeNames: List<String> = emptyList(),
)
