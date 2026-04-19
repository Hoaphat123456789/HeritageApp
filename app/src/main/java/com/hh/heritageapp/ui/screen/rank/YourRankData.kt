package com.hh.heritageapp.ui.screen.rank

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.hh.heritageapp.R

enum class RankTier(
    @param:StringRes val displayNameRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    IRON(R.string.rank_tier_iron, R.drawable.ic_rank_iron),
    BRONZE(R.string.rank_tier_bronze, R.drawable.ic_rank_bronze),
    SILVER(R.string.rank_tier_silver, R.drawable.ic_rank_silver),
    GOLD(R.string.rank_tier_gold, R.drawable.ic_rank_gold),
    PLATINUM(R.string.rank_tier_platinum, R.drawable.ic_rank_platinum),
    EMERALD(R.string.rank_tier_emerald, R.drawable.ic_rank_emerald),
    DIAMOND(R.string.rank_tier_diamond, R.drawable.ic_rank_diamond),
    MASTER(R.string.rank_tier_master, R.drawable.ic_rank_master),
    GRANDMASTER(R.string.rank_tier_grandmaster, R.drawable.ic_rank_grandmaster),
    CHALLENGER(R.string.rank_tier_challenger, R.drawable.ic_rank_challenger),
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
