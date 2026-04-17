package com.hh.heritageapp.ui.screen.rank

import androidx.annotation.DrawableRes
import com.hh.heritageapp.R

enum class RankTier(
    val displayName: String,
    @param:DrawableRes val iconRes: Int,
) {
    IRON("Iron", R.drawable.ic_rank_iron),
    BRONZE("Bronze", R.drawable.ic_rank_bronze),
    SILVER("Silver", R.drawable.ic_rank_silver),
    GOLD("Gold", R.drawable.ic_rank_gold),
    PLATINUM("Platinum", R.drawable.ic_rank_platinum),
    EMERALD("Emerald", R.drawable.ic_rank_emerald),
    DIAMOND("Diamond", R.drawable.ic_rank_diamond),
    MASTER("Master", R.drawable.ic_rank_master),
    GRANDMASTER("Grandmaster", R.drawable.ic_rank_grandmaster),
    CHALLENGER("Challenger", R.drawable.ic_rank_challenger),
}

data class RankLadderItem(
    val tier: RankTier,
    val isCurrentRank: Boolean,
)

data class YourRankState(
    val username: String = "",
    val currentTier: RankTier = RankTier.IRON,
    val rankNumber: Int = 1,
    val level: Int = 0,
    val stars: Int = 0,
    val starsRequired: Int = 5,
    val progressPercent: Float = 0f,
    val ladder: List<RankLadderItem> = emptyList(),
)
