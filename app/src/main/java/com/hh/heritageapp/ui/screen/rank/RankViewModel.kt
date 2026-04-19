package com.hh.heritageapp.ui.screen.rank

import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.respone.PlayerProfileResponse
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class RankViewModel @Inject constructor(
    private val repository: HeriRepository,
) : BaseViewModelHerit() {

    private val initialRankState = buildInitialRankState()

    private val _rankState = MutableStateFlow(initialRankState)
    val rankState: StateFlow<YourRankState> = _rankState.asStateFlow()

    val rankItems: StateFlow<List<RankListItem>> = _rankState
        .map { it.toListItems() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            initialRankState.toListItems(),
        )

    init {
        loadPlayerRank()
    }

    fun loadPlayerRank() {
        viewModelScope.launch {
            justSubscribe(
                source = repository.getPlayer(),
                progressType = ProgressType.NoProgress,
            ).collect { profile ->
                _rankState.value = profile.toYourRankState()
            }
        }
    }
}

private fun buildInitialRankState(): YourRankState {
    val currentTier = RankTier.IRON
    return YourRankState(
        username = "",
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

private fun mapApiRankToTier(apiRank: Int?): RankTier {
    val oneBased = apiRank?.takeIf { it > 0 } ?: 1
    val index = (oneBased - 1).coerceIn(0, RankTier.entries.lastIndex)
    return RankTier.entries[index]
}

private fun PlayerProfileResponse.toYourRankState(): YourRankState {
    val tier = mapApiRankToTier(rank)
    val starsNow = rankProgress ?: 0
    val cap = maxPlay?.takeIf { it > 0 } ?: 5
    val percent = if (cap > 0) min(100f, starsNow.toFloat() / cap.toFloat() * 100f) else 0f
    val ladder = RankTier.entries.map { t ->
        RankLadderItem(tier = t, isCurrentRank = t == tier)
    }
    val displayName = name?.takeIf { it.isNotBlank() }
        ?: email?.takeIf { it.isNotBlank() }
        ?: ""
    return YourRankState(
        username = displayName,
        currentTier = tier,
        rankNumber = rank?.takeIf { it > 0 } ?: 1,
        level = level ?: 0,
        stars = starsNow,
        starsRequired = cap,
        progressPercent = percent,
        ladder = ladder,
    )
}

private fun YourRankState.toListItems(): List<RankListItem> = buildList {
    add(RankListItem.Hero(username, currentTier, rankNumber))
    add(RankListItem.ProgressCard(stars, starsRequired, progressPercent, rankNumber, level))
    add(RankListItem.LadderHeader)
    addAll(ladder.map { RankListItem.LadderItem(it.tier, it.isCurrentRank) })
}
