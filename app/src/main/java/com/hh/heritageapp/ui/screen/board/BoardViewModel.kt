package com.hh.heritageapp.ui.screen.board

import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class BoardViewModel @Inject constructor() : BaseViewModelHerit() {

    private val _boardItems = MutableStateFlow<List<BoardListItem>>(buildMockData())
    val boardItems: StateFlow<List<BoardListItem>> = _boardItems.asStateFlow()

    private fun buildMockData(): List<BoardListItem> = buildList {
        add(
            BoardListItem.Podium(
                rank1 = PodiumPlayer(1, "The Archivist", 18940),
                rank2 = PodiumPlayer(2, "Marco Polo", 14205),
                rank3 = PodiumPlayer(3, "Athena_99", 12880),
            ),
        )
        add(BoardListItem.PlayerRow(4, "CartoGeek", "88201", 38, 11450, false, R.drawable.ava_4))
        add(BoardListItem.PlayerRow(5, "Scholar_1", "44921", 42, 10920, true, R.drawable.ava_5))
        add(BoardListItem.PlayerRow(6, "GeoMaster_Pro", "32290", 35, 10105, false, R.drawable.ava_6))
        add(BoardListItem.PlayerRow(7, "Lara_Arch", "10294", 40, 9840, false, R.drawable.ava_7))
        add(BoardListItem.PlayerRow(8, "VascoDeGama", "77102", 31, 9510, false, R.drawable.ava_8))
        add(BoardListItem.PlayerRow(9, "HistoryStar", "55821", 28, 9120, false, R.drawable.ava_9))
        add(BoardListItem.PlayerRow(10, "AncientOne", "63409", 44, 8750, false, R.drawable.ava_10))
        add(BoardListItem.PlayerRow(11, "ExplorerX", "21034", 25, 8300, false, R.drawable.ava_11))
        add(BoardListItem.PlayerRow(12, "HeritagePro", "70012", 33, 7960, false, R.drawable.ava_12))
    }
}
