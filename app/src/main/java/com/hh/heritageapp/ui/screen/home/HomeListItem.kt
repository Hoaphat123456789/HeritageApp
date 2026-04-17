package com.hh.heritageapp.ui.screen.home

sealed class HomeListItem {

    data class Hero(
        val badge: String = "VIETNAM SPECIAL",
        val titleLine1: String = "Discover the",
        val titleHighlight: String = "Unseen\nVietnam."
    ) : HomeListItem()

    data class LiveNow(
        val liveLabel: String = "LIVE NOW",
        val description: String = "Archivists exploring",
        val extraCount: String = "+12k"
    ) : HomeListItem()

    data class QuestHeader(
        val title: String = "Today's Quest",
        val subtitle: String = "Uncover the secrets of central Vietnam"
    ) : HomeListItem()

    data class QuestCard(
        val levelTag: String = "HERITAGE LEVEL IV",
        val title: String = "Champa Kingdom's Legacy",
        val difficultyFilled: Int = 2,
        val difficultyTotal: Int = 3
    ) : HomeListItem()

    data class Leaderboard(
        val title: String = "Imperial Scholars",
        val topEntries: List<LeaderboardEntry> = listOf(
            LeaderboardEntry(1, "Trần Hưng Đạo", "12,450 XP"),
            LeaderboardEntry(2, "Nguyễn Du", "11,900 XP")
        ),
        val myRank: Int = 42,
        val myName: String = "You (The Archivist)",
        val myXp: String = "2,100 XP"
    ) : HomeListItem()

    data class UnlockArchives(
        val title: String = "Unlock the Global Archives",
        val description: String = "Participate in regional events to unlock the Hidden Silk Road and Mayan Echoes expansions."
    ) : HomeListItem()
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val xp: String
)
