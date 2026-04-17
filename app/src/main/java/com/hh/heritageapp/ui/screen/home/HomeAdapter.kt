package com.hh.heritageapp.ui.screen.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.databinding.ItemHomeHeroBinding
import com.hh.heritageapp.databinding.ItemHomeLiveNowBinding
import com.hh.heritageapp.databinding.ItemHomeQuestCardBinding
import com.hh.heritageapp.databinding.ItemHomeQuestHeaderBinding
import com.hh.heritageapp.databinding.ItemHomeLeaderboardBinding
import com.hh.heritageapp.databinding.ItemHomeUnlockArchivesBinding

class HomeAdapter(
    private val onStartGuessing: () -> Unit,
    private val onViewMap: () -> Unit,
    private val onSeeAll: () -> Unit,
    private val onEmbark: () -> Unit,
    private val onGlobalStandings: () -> Unit
) : ListAdapter<HomeListItem, RecyclerView.ViewHolder>(HomeDiffCallback()) {

    companion object {
        private const val TYPE_HERO = 0
        private const val TYPE_LIVE_NOW = 1
        private const val TYPE_QUEST_HEADER = 2
        private const val TYPE_QUEST_CARD = 3
        private const val TYPE_LEADERBOARD = 4
        private const val TYPE_UNLOCK_ARCHIVES = 5
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is HomeListItem.Hero -> TYPE_HERO
        is HomeListItem.LiveNow -> TYPE_LIVE_NOW
        is HomeListItem.QuestHeader -> TYPE_QUEST_HEADER
        is HomeListItem.QuestCard -> TYPE_QUEST_CARD
        is HomeListItem.Leaderboard -> TYPE_LEADERBOARD
        is HomeListItem.UnlockArchives -> TYPE_UNLOCK_ARCHIVES
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HERO -> HeroViewHolder(ItemHomeHeroBinding.inflate(inflater, parent, false))
            TYPE_LIVE_NOW -> LiveNowViewHolder(ItemHomeLiveNowBinding.inflate(inflater, parent, false))
            TYPE_QUEST_HEADER -> QuestHeaderViewHolder(ItemHomeQuestHeaderBinding.inflate(inflater, parent, false))
            TYPE_QUEST_CARD -> QuestCardViewHolder(ItemHomeQuestCardBinding.inflate(inflater, parent, false))
            TYPE_LEADERBOARD -> LeaderboardViewHolder(ItemHomeLeaderboardBinding.inflate(inflater, parent, false))
            TYPE_UNLOCK_ARCHIVES -> UnlockArchivesViewHolder(ItemHomeUnlockArchivesBinding.inflate(inflater, parent, false))
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is HomeListItem.Hero -> (holder as HeroViewHolder).bind(item)
            is HomeListItem.LiveNow -> (holder as LiveNowViewHolder).bind(item)
            is HomeListItem.QuestHeader -> (holder as QuestHeaderViewHolder).bind(item)
            is HomeListItem.QuestCard -> (holder as QuestCardViewHolder).bind(item)
            is HomeListItem.Leaderboard -> (holder as LeaderboardViewHolder).bind(item)
            is HomeListItem.UnlockArchives -> (holder as UnlockArchivesViewHolder).bind(item)
        }
    }

    // ── ViewHolders ──────────────────────────────────────────────────────────

    inner class HeroViewHolder(
        private val binding: ItemHomeHeroBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.Hero) {
            binding.tvHeroBadge.text = item.badge
            binding.tvHeroTitle.text = item.titleLine1
            binding.tvHeroHighlight.text = item.titleHighlight
            binding.btnStartGuessing.setOnClickListener { onStartGuessing() }
            binding.btnViewMap.setOnClickListener { onViewMap() }
        }
    }

    inner class LiveNowViewHolder(
        private val binding: ItemHomeLiveNowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.LiveNow) {
            binding.tvLiveNowDescription.text = item.description
            binding.tvAvatarCount.text = item.extraCount
        }
    }

    inner class QuestHeaderViewHolder(
        private val binding: ItemHomeQuestHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.QuestHeader) {
            binding.tvQuestTitle.text = item.title
            binding.tvQuestSubtitle.text = item.subtitle
            binding.tvSeeAll.setOnClickListener { onSeeAll() }
        }
    }

    inner class QuestCardViewHolder(
        private val binding: ItemHomeQuestCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.QuestCard) {
            binding.tvQuestLevel.text = item.levelTag
            binding.tvQuestTitle.text = item.title
            applyDifficultyBars(item.difficultyFilled, item.difficultyTotal)
            binding.btnEmbark.setOnClickListener { onEmbark() }
        }

        private fun applyDifficultyBars(filled: Int, total: Int) {
            val bars = listOf(binding.vDiffBar1, binding.vDiffBar2, binding.vDiffBar3)
            bars.forEachIndexed { index, bar ->
                val drawableRes = if (index < filled) {
                    com.hh.heritageapp.R.drawable.bg_home_diff_bar_active
                } else {
                    com.hh.heritageapp.R.drawable.bg_home_diff_bar_inactive
                }
                bar.setBackgroundResource(drawableRes)
            }
        }
    }

    inner class LeaderboardViewHolder(
        private val binding: ItemHomeLeaderboardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.Leaderboard) {
            binding.tvLeaderboardTitle.text = item.title

            item.topEntries.getOrNull(0)?.let {
                binding.tvRank1.text = it.rank.toString()
                binding.tvName1.text = it.name
                binding.tvXp1.text = it.xp
            }
            item.topEntries.getOrNull(1)?.let {
                binding.tvRank2.text = it.rank.toString()
                binding.tvName2.text = it.name
                binding.tvXp2.text = it.xp
            }

            binding.tvMyRank.text = item.myRank.toString()
            binding.tvMyName.text = item.myName
            binding.tvMyXp.text = item.myXp

            binding.btnGlobalStandings.setOnClickListener { onGlobalStandings() }
        }
    }

    inner class UnlockArchivesViewHolder(
        private val binding: ItemHomeUnlockArchivesBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.UnlockArchives) {
            binding.tvUnlockTitle.text = item.title
            binding.tvUnlockDescription.text = item.description
        }
    }

    // ── DiffCallback ─────────────────────────────────────────────────────────

    class HomeDiffCallback : DiffUtil.ItemCallback<HomeListItem>() {
        override fun areItemsTheSame(oldItem: HomeListItem, newItem: HomeListItem): Boolean =
            oldItem::class == newItem::class

        override fun areContentsTheSame(oldItem: HomeListItem, newItem: HomeListItem): Boolean =
            oldItem == newItem
    }
}
