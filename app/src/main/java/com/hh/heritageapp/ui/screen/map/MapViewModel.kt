package com.hh.heritageapp.ui.screen.map

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BaseViewModelHerit() {

    private val _spotsState = MutableStateFlow<List<ScenicSpot>>(emptyList())
    val spotsState: StateFlow<List<ScenicSpot>> = _spotsState.asStateFlow()

    private val _mapStyleJson = MutableStateFlow<String?>(null)
    val mapStyleJson: StateFlow<String?> = _mapStyleJson.asStateFlow()

    /** Một địa danh ngẫu nhiên từ danh sách đã load; null nếu chưa có dữ liệu. */
    fun randomSpotOrNull(): ScenicSpot? = _spotsState.value.randomOrNull()

    init {
        loadMapData()
    }

    private fun loadMapData() {
        executeWithCallback(
            action = {
                val json = context.assets.open(ASSET_JSON).bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<ScenicSpot>>() {}.type
                val spots: List<ScenicSpot> = Gson().fromJson(json, type)

                val styleJson = context.resources.openRawResource(R.raw.map_style_dark)
                    .bufferedReader().use { it.readText() }

                Pair(spots, styleJson)
            },
            onSuccess = { (spots, styleJson) ->
                _spotsState.value = spots
                _mapStyleJson.value = styleJson
            },
        )
    }

    companion object {
        private const val ASSET_JSON = "vietnam_scenic_spots.json"
    }
}
