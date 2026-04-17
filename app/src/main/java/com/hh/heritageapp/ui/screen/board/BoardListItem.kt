package com.hh.heritageapp.ui.screen.board

sealed class BoardListItem {

    data class Podium(
        val rank1: PodiumPlayer,
        val rank2: PodiumPlayer,
        val rank3: PodiumPlayer,
    ) : BoardListItem()

    data class PlayerRow(
        val rank: Int,
        val username: String,
        val userId: String,
        val level: Int,
        val points: Int,
        val isCurrentUser: Boolean,
        val resId: Int,
    ) : BoardListItem()
}

data class PodiumPlayer(
    val rank: Int,
    val username: String,
    val points: Int,
)
