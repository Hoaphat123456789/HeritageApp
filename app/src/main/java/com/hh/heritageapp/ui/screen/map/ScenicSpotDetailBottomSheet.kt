package com.hh.heritageapp.ui.screen.map

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.os.BundleCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.drawable.Drawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.BottomSheetScenicSpotDetailBinding
import androidx.core.net.toUri

class ScenicSpotDetailBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetScenicSpotDetailBinding? = null
    private val binding get() = _binding!!

    private val nearbyAdapter = NearbySpotAdapter()

    override fun getTheme(): Int = R.style.Theme_HeritageApp_BottomSheet_Dark

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetScenicSpotDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val spot = requireArguments().parcelableSpot() ?: run {
            dismiss()
            return
        }
        bindSpotData(spot)
        setupNearbyRecyclerView(spot)
    }

    private fun bindSpotData(spot: ScenicSpot) {
        // Hero image
        if (!spot.imageUrl.isNullOrEmpty()) {
            binding.pbHeroImage.visibility = View.VISIBLE
            Glide.with(this)
                .load(spot.imageUrl)
                .placeholder(R.color.home_hero_placeholder)
                .thumbnail(0.1f)
                .override(800, 600)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>,
                        isFirstResource: Boolean,
                    ): Boolean {
                        hideHeroProgress()
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean,
                    ): Boolean {
                        hideHeroProgress()
                        return false
                    }
                })
                .into(binding.ivHeroImage)
        }

        // Region / category tags
        binding.tvTagRegion.text = spot.region ?: spot.province.uppercase()
        binding.tvTagCategory.text = spot.category ?: getString(R.string.spot_category_default)
        bindTagStyle(spot.category)

        // Header
        binding.tvSpotName.text = spot.name
        binding.tvSubtitle.text = spot.province

        // Description: dùng detail nếu có, fallback summary
        binding.tvDescription.text = spot.detail.ifEmpty { spot.summary }

        // Details grid
        val emptyValue = getString(R.string.spot_detail_value_empty)
        binding.tvYearValue.text = spot.yearRecognized ?: emptyValue
        binding.tvOtherNamesValue.text = spot.otherNames ?: emptyValue

        // Open in Maps
        binding.tvOpenInMaps.setOnClickListener {
            val uri = "geo:${spot.latitude},${spot.longitude}?q=${Uri.encode(spot.name)}".toUri()
            val intent = Intent(Intent.ACTION_VIEW, uri)
            if (intent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), getString(R.string.no_map), Toast.LENGTH_SHORT).show()
            }
        }

        // Bookmark
        binding.btnBookmark.setOnClickListener {
            Toast.makeText(
                requireContext(),
                getString(R.string.map_spot_bookmark_saved, spot.name),
                Toast.LENGTH_SHORT,
            ).show()
        }

        // SEE ALL nearby
        binding.tvNearbySeAll.setOnClickListener {
            Toast.makeText(requireContext(), getString(R.string.view_address), Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideHeroProgress() {
        _binding?.pbHeroImage?.visibility = View.GONE
    }

    private fun bindTagStyle(category: String?) {
        val isNatural = category?.contains("NATURAL", ignoreCase = true) == true
            || category?.contains("MIXED", ignoreCase = true) == true
        if (isNatural) {
            binding.tvTagCategory.setBackgroundResource(R.drawable.bg_spot_tag_green)
        } else {
            binding.tvTagCategory.setBackgroundResource(R.drawable.bg_spot_tag_gold)
            binding.tvTagCategory.setTextColor(requireContext().getColor(R.color.home_green_forest))
        }
    }

    private fun setupNearbyRecyclerView(currentSpot: ScenicSpot) {
        binding.rvNearby.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = nearbyAdapter
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                nearbyItemsFromAsset(currentSpot)
            }
            if (isAdded) {
                nearbyAdapter.submitList(items)
            }
        }
    }

    private fun nearbyItemsFromAsset(currentSpot: ScenicSpot): List<NearbySpotItem> {
        val all = loadAllSpotsCached(requireContext().applicationContext)
        return all
            .filter { it.id != currentSpot.id }
            .shuffled()
            .take(3)
            .map { NearbySpotItem(name = it.name, imageUrl = it.imageUrl) }
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog ?: return
        val sheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            ?: return

        // Clear container background + tint so bg_bottom_sheet shape shows without white corners
        sheet.background = null
        sheet.backgroundTintList = null

        val behavior = BottomSheetBehavior.from(sheet)
        behavior.peekHeight = resources.getDimensionPixelSize(R.dimen.map_spot_bottom_sheet_peek)
        behavior.skipCollapsed = false
        behavior.isFitToContents = true
        behavior.isDraggable = true
        behavior.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun Bundle.parcelableSpot(): ScenicSpot? =
        BundleCompat.getParcelable(this, ARG_SPOT, ScenicSpot::class.java)

    companion object {
        const val TAG = "ScenicSpotDetailBottomSheet"
        private const val ARG_SPOT = "arg_spot"
        private const val ASSET_JSON = "vietnam_scenic_spots.json"

        private val spotsCacheLock = Any()
        private var cachedSpots: List<ScenicSpot>? = null

        private fun loadAllSpotsCached(context: android.content.Context): List<ScenicSpot> {
            synchronized(spotsCacheLock) {
                cachedSpots?.let { return it }
                val json = context.assets.open(ASSET_JSON).bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<ScenicSpot>>() {}.type
                val list: List<ScenicSpot> = Gson().fromJson(json, type)
                cachedSpots = list
                return list
            }
        }

        fun newInstance(spot: ScenicSpot): ScenicSpotDetailBottomSheet =
            ScenicSpotDetailBottomSheet().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_SPOT, spot)
                }
            }
    }
}
