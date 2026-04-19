package com.hh.heritageapp.ui.screen.home

sealed class HomeListItem {

    data class Hero(
        val badge: String,
        val titleLine1: String,
        val titleHighlight: String,
    ) : HomeListItem()

    data class LiveNow(
        val description: String,
        val extraCount: String,
    ) : HomeListItem()

    data class QuestHeader(
        val title: String,
        val subtitle: String,
    ) : HomeListItem()

    data class QuestCard(
        val levelTag: String,
        val title: String,
        val difficultyFilled: Int = 2,
        val difficultyTotal: Int = 3,
    ) : HomeListItem()

    data class Leaderboard(
        val title: String,
        val topEntries: List<LeaderboardEntry>,
        val myRank: Int,
        val myName: String,
        val myXp: String,
    ) : HomeListItem()

    data class UnlockArchives(
        val title: String,
        val description: String,
    ) : HomeListItem()
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val xp: String
)
