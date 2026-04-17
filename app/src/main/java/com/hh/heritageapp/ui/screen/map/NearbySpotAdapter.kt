package com.hh.heritageapp.ui.screen.map

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hh.heritageapp.databinding.ItemNearbySpotCardBinding

data class NearbySpotItem(
    val name: String,
    val imageUrl: String? = null,
)

class NearbySpotAdapter :
    ListAdapter<NearbySpotItem, NearbySpotAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNearbySpotCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemNearbySpotCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NearbySpotItem) {
            binding.tvNearbyName.text = item.name
            if (!item.imageUrl.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(item.imageUrl)
                    .centerCrop()
                    .placeholder(0xFF1A3A2A.toInt().toDrawable())
                    .into(binding.ivNearbyImage)
            } else {
                binding.ivNearbyImage.setImageDrawable(null)
                binding.ivNearbyImage.setBackgroundColor(0xFF1A3A2A.toInt())
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<NearbySpotItem>() {
        override fun areItemsTheSame(oldItem: NearbySpotItem, newItem: NearbySpotItem) =
            oldItem.name == newItem.name

        override fun areContentsTheSame(oldItem: NearbySpotItem, newItem: NearbySpotItem) =
            oldItem == newItem
    }
}
