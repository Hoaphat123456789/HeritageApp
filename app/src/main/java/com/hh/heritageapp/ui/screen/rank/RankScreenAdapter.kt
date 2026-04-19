package com.hh.heritageapp.ui.screen.rank

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.ItemRankHeroBinding
import com.hh.heritageapp.databinding.ItemRankLadderBinding
import com.hh.heritageapp.databinding.ItemRankLadderHeaderBinding
import com.hh.heritageapp.databinding.ItemRankProgressCardBinding
import java.util.Locale

class RankScreenAdapter(
    private val onRankNow: () -> Unit,
) : ListAdapter<RankListItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        const val TYPE_HERO = 0
        const val TYPE_PROGRESS = 1
        const val TYPE_LADDER_HEADER = 2
        const val TYPE_LADDER_ITEM = 3
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is RankListItem.Hero -> TYPE_HERO
        is RankListItem.ProgressCard -> TYPE_PROGRESS
        is RankListItem.LadderHeader -> TYPE_LADDER_HEADER
        is RankListItem.LadderItem -> TYPE_LADDER_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HERO -> HeroViewHolder(ItemRankHeroBinding.inflate(inflater, parent, false))
            TYPE_PROGRESS -> ProgressViewHolder(ItemRankProgressCardBinding.inflate(inflater, parent, false))
            TYPE_LADDER_HEADER -> LadderHeaderViewHolder(ItemRankLadderHeaderBinding.inflate(inflater, parent, false))
            else -> LadderItemViewHolder(ItemRankLadderBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is RankListItem.Hero -> (holder as HeroViewHolder).bind(item)
            is RankListItem.ProgressCard -> (holder as ProgressViewHolder).bind(item)
            is RankListItem.LadderHeader -> Unit
            is RankListItem.LadderItem -> (holder as LadderItemViewHolder).bind(item)
        }
    }

    inner class HeroViewHolder(
        private val binding: ItemRankHeroBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RankListItem.Hero) {
            val ctx = binding.root.context
            binding.ivRankHeroIcon.setImageResource(item.tier.iconRes)
            binding.tvRankUsername.text = item.username
            val tierUpper = ctx.getString(item.tier.displayNameRes).uppercase(Locale.getDefault())
            binding.tvRankSubtitle.text =
                ctx.getString(R.string.rank_hero_subtitle_fmt, item.rankNumber, tierUpper)
        }
    }

    inner class ProgressViewHolder(
        private val binding: ItemRankProgressCardBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.btnRankNow.setOnClickListener { onRankNow() }
        }

        fun bind(item: RankListItem.ProgressCard) {
            val ctx = binding.root.context
            binding.tvProgressStars.text =
                ctx.getString(R.string.rank_progress_stars_fmt, item.stars, item.starsRequired)
            binding.tvProgressPercent.text =
                ctx.getString(R.string.rank_progress_percent_fmt, item.progressPercent.toInt())
            binding.progressBarRank.progress = item.progressPercent.toInt()
            binding.tvStatRankTier.text = item.rankNumber.toString()
            binding.tvStatLevel.text = item.level.toString()
            binding.tvStatStars.text = item.stars.toString()
        }
    }

    class LadderHeaderViewHolder(
        binding: ItemRankLadderHeaderBinding,
    ) : RecyclerView.ViewHolder(binding.root)

    inner class LadderItemViewHolder(
        private val binding: ItemRankLadderBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RankListItem.LadderItem) {
            val ctx = binding.root.context
            binding.ivRankTierIcon.setImageResource(item.tier.iconRes)
            binding.tvRankTierName.text = ctx.getString(item.tier.displayNameRes)

            if (item.isCurrentRank) {
                binding.root.alpha = 1f
                binding.root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_rank_ladder_active)
                binding.tvRankTierName.setTextColor(ContextCompat.getColor(ctx, R.color.rank_gold_text_active))
            } else {
                binding.root.alpha = 0.6f
                binding.root.background = ContextCompat.getDrawable(ctx, R.drawable.bg_rank_ladder_inactive)
                val textColor = when (item.tier) {
                    RankTier.GOLD, RankTier.CHALLENGER ->
                        ContextCompat.getColor(ctx, R.color.home_gold)
                    RankTier.EMERALD ->
                        ContextCompat.getColor(ctx, R.color.home_green_active)
                    else ->
                        ContextCompat.getColor(ctx, R.color.home_text_primary)
                }
                binding.tvRankTierName.setTextColor(textColor)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<RankListItem>() {
        override fun areItemsTheSame(old: RankListItem, new: RankListItem): Boolean =
            when {
                old is RankListItem.Hero && new is RankListItem.Hero -> true
                old is RankListItem.ProgressCard && new is RankListItem.ProgressCard -> true
                old is RankListItem.LadderHeader && new is RankListItem.LadderHeader -> true
                old is RankListItem.LadderItem && new is RankListItem.LadderItem -> old.tier == new.tier
                else -> false
            }

        override fun areContentsTheSame(old: RankListItem, new: RankListItem): Boolean =
            old == new
    }
}
