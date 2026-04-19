package com.hh.heritageapp.ui.screen.home

import android.content.Context
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BaseViewModelHerit() {

    private val _homeContent = MutableStateFlow<List<HomeListItem>>(emptyList())
    val homeContent: StateFlow<List<HomeListItem>> = _homeContent.asStateFlow()

    init {
        loadHomeContent()
    }

    private fun loadHomeContent() {
        val c = context
        _homeContent.value = listOf(
            HomeListItem.Hero(
                badge = c.getString(R.string.vietnam_special),
                titleLine1 = c.getString(R.string.discover_the),
                titleHighlight = c.getString(R.string.unseen_nvietnam),
            ),
            HomeListItem.LiveNow(
                description = c.getString(R.string.archivists_exploring),
                extraCount = c.getString(R.string._12k),
            ),
            HomeListItem.QuestHeader(
                title = c.getString(R.string.today_s_quest),
                subtitle = c.getString(R.string.uncover_the_secrets_of_central_vietnam),
            ),
            HomeListItem.QuestCard(
                levelTag = c.getString(R.string.heritage_level_iv),
                title = c.getString(R.string.champa_kingdom_s_legacy),
            ),
            HomeListItem.Leaderboard(
                title = c.getString(R.string.imperial_scholars),
                topEntries = listOf(
                    LeaderboardEntry(1, c.getString(R.string.tr_n_h_ng_o), c.getString(R.string._12_450_xp)),
                    LeaderboardEntry(2, c.getString(R.string.nguy_n_du), c.getString(R.string._11_900_xp)),
                ),
                myRank = 42,
                myName = c.getString(R.string.you_the_archivist),
                myXp = c.getString(R.string._2_100_xp),
            ),
            HomeListItem.UnlockArchives(
                title = c.getString(R.string.unlock_the_global_archives),
                description = c.getString(
                    R.string.participate_in_regional_events_to_unlock_the_hidden_silk_road_and_mayan_echoes_expansions,
                ),
            ),
        )
    }
}
