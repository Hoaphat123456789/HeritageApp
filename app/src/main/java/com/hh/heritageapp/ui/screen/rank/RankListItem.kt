package com.hh.heritageapp.ui.screen.rank

sealed class RankListItem {

    data class Hero(
        val username: String,
        val tier: RankTier,
        val rankNumber: Int,
    ) : RankListItem()

    data class ProgressCard(
        val stars: Int,
        val starsRequired: Int,
        val progressPercent: Float,
        val rankNumber: Int,
        val level: Int,
    ) : RankListItem()

    data object LadderHeader : RankListItem()

    data class LadderItem(
        val tier: RankTier,
        val isCurrentRank: Boolean,
    ) : RankListItem()
}
