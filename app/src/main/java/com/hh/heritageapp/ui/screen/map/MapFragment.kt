package com.hh.heritageapp.ui.screen.map

import android.view.View
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.clustering.ClusterManager
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentMapBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MapFragment : BaseFragmentHerit<FragmentMapBinding, MapViewModel>({
    FragmentMapBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<MapViewModel>
        get() = MapViewModel::class.java

    private var googleMap: GoogleMap? = null
    private var clusterManager: ClusterManager<SpotClusterItem>? = null

    // Phát signal khi GoogleMap object sẵn sàng, dùng để đồng bộ với data flow
    private val mapReadyFlow = MutableStateFlow<GoogleMap?>(null)

    override fun initControl(view: View, savedInstanceState: android.os.Bundle?) {
        // Hide toàn bộ container (không gọi requireView() trên child fragment vì view của nó
        // chưa chắc đã được tạo tại thời điểm này → tránh IllegalStateException).
        binding.mapHost.alpha = 0f
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapHost) as SupportMapFragment
        mapFragment.getMapAsync { map ->
            googleMap = map
            setupMapConfig(map, mapFragment.requireView())
            mapReadyFlow.value = map
        }
    }

    override fun observer() {
        // Chờ CẢ HAI: map object sẵn sàng VÀ style JSON đã load từ IO thread.
        // combine() giải quyết race condition giữa getMapAsync và executeWithCallback(IO).
        combine(
            mapReadyFlow.filterNotNull(),
            viewModel.mapStyleJson.filterNotNull(),
        ) { map, styleJson -> map to styleJson }
            .take(1)
            .onEach { (map, styleJson) ->
                map.runCatching { setMapStyle(MapStyleOptions(styleJson)) }
                // Fade in map + ẩn loading cùng lúc khi tiles đã render xong với style đúng.
                map.setOnMapLoadedCallback {
                    view?.let {
                        binding.mapHost.animate().alpha(1f).setDuration(250).start()
                        binding.mapLoadingView.animate().alpha(0f).setDuration(200)
                            .withEndAction { binding.mapLoadingView.visibility = View.GONE }
                            .start()
                    }
                }
            }
            .launchIn(scope)

        // Cluster setup: chờ map sẵn sàng và spots đã load
        combine(
            mapReadyFlow.filterNotNull(),
            viewModel.spotsState.filter { it.isNotEmpty() },
        ) { map, spots -> map to spots }
            .take(1)
            .onEach { (map, spots) ->
                if (clusterManager == null) setupClusterManager(map, spots)
            }
            .launchIn(scope)
    }

    private fun setupMapConfig(map: GoogleMap, mapView: View) {
        map.mapType = GoogleMap.MAP_TYPE_NORMAL

        map.uiSettings.apply {
            isZoomControlsEnabled = true
            isCompassEnabled = true
        }

        val vietnamBounds = LatLngBounds(
            LatLng(8.35, 102.10),
            LatLng(23.55, 109.55),
        )
        map.setLatLngBoundsForCameraTarget(vietnamBounds)
        map.setMinZoomPreference(5.5f)
        map.setMaxZoomPreference(18f)

        val padding = resources.getDimensionPixelSize(R.dimen.map_bounds_padding)
        // Overload với explicit width/height không cần view đã layout, move camera trước khi tiles render.
        runCatching {
            map.moveCamera(
                CameraUpdateFactory.newLatLngBounds(
                    vietnamBounds,
                    mapView.width,
                    mapView.height,
                    padding,
                ),
            )
        }.onFailure {
            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(LatLng(16.0, 106.5), 5.8f),
            )
        }
    }

    private fun setupClusterManager(map: GoogleMap, spots: List<ScenicSpot>) {
        val manager = ClusterManager<SpotClusterItem>(requireContext(), map)
        clusterManager = manager

        map.setOnCameraIdleListener(manager)
        map.setOnMarkerClickListener(manager)

        manager.setOnClusterItemClickListener { item ->
            ScenicSpotDetailBottomSheet.newInstance(item.spot)
                .show(parentFragmentManager, ScenicSpotDetailBottomSheet.TAG)
            true
        }

        manager.addItems(spots.map { SpotClusterItem(it) })
        manager.cluster()
    }

    override fun onResume() {
        super.onResume()
        showRandomSpotBottomSheetIfPossible()
    }

    /**
     * Một lần duy nhất mỗi khi mở app (cold start): hiển thị bottom sheet địa danh ngẫu nhiên.
     * Chuyển tab rồi quay lại Map sẽ không mở lại. Chờ [MapViewModel.spotsState] load xong nếu cần.
     */
    private fun showRandomSpotBottomSheetIfPossible() {
        synchronized(randomSpotSheetLock) {
            if (randomSpotSheetShownThisAppSession) return
        }
        scope.launch {
            viewModel.spotsState.filter { it.isNotEmpty() }.first()
            if (!isAdded) return@launch
            val spot = viewModel.randomSpotOrNull() ?: return@launch
            synchronized(randomSpotSheetLock) {
                if (randomSpotSheetShownThisAppSession) return@launch
                randomSpotSheetShownThisAppSession = true
            }
            val fm = parentFragmentManager
            (fm.findFragmentByTag(ScenicSpotDetailBottomSheet.TAG) as? ScenicSpotDetailBottomSheet)
                ?.dismissAllowingStateLoss()
            ScenicSpotDetailBottomSheet.newInstance(spot)
                .show(fm, ScenicSpotDetailBottomSheet.TAG)
        }
    }

    override fun onDestroyView() {
        googleMap = null
        clusterManager = null
        mapReadyFlow.value = null
        super.onDestroyView()
    }

    override fun listener() {}

    companion object {
        private val randomSpotSheetLock = Any()
        private var randomSpotSheetShownThisAppSession = false
    }
}
