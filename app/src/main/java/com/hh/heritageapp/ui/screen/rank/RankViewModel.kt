package com.hh.heritageapp.ui.screen.rank

import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class RankViewModel @Inject constructor() : BaseViewModelHerit() {

    private val _rankState = MutableStateFlow(buildMockState())
    val rankState: StateFlow<YourRankState> = _rankState.asStateFlow()

    val rankItems: StateFlow<List<RankListItem>> = MutableStateFlow(
        _rankState.value.toListItems()
    ).asStateFlow()

    private fun buildMockState(): YourRankState {
        val currentTier = RankTier.IRON
        return YourRankState(
            username = "HOAPHAT",
            currentTier = currentTier,
            rankNumber = 1,
            level = 0,
            stars = 0,
            starsRequired = 5,
            progressPercent = 0f,
            ladder = RankTier.entries.map { tier ->
                RankLadderItem(tier = tier, isCurrentRank = tier == currentTier)
            },
        )
    }
}

private fun YourRankState.toListItems(): List<RankListItem> = buildList {
    add(RankListItem.Hero(username, currentTier, rankNumber))
    add(RankListItem.ProgressCard(stars, starsRequired, progressPercent, rankNumber, level))
    add(RankListItem.LadderHeader)
    addAll(ladder.map { RankListItem.LadderItem(it.tier, it.isCurrentRank) })
}
