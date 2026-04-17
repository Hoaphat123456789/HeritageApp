package com.hh.heritageapp.ui.screen.home

import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : BaseViewModelHerit() {

    private val _homeContent = MutableStateFlow<List<HomeListItem>>(emptyList())
    val homeContent: StateFlow<List<HomeListItem>> = _homeContent.asStateFlow()

    init {
        loadHomeContent()
    }

    private fun loadHomeContent() {
        _homeContent.value = listOf(
            HomeListItem.Hero(),
            HomeListItem.LiveNow(),
            HomeListItem.QuestHeader(),
            HomeListItem.QuestCard(),
            HomeListItem.Leaderboard(),
            HomeListItem.UnlockArchives()
        )
    }
}
