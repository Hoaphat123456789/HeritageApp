package com.hh.heritageapp.ui.screen.study

sealed class StudyListItem {

    data object Header : StudyListItem()

    data class Stats(
        val knowledgeDepth: Int,
        val lessons: Int,
    ) : StudyListItem()

    data class FeaturedBanner(
        val title: String,
    ) : StudyListItem()

    data object SiteHeader : StudyListItem()

    data class SiteCard(
        val id: String,
        val name: String,
        val type: String,
        val level: Int,
        val resId: Int
    ) : StudyListItem()

    data class FeaturedArtifact(
        val name: String,
        val subtitle: String,
    ) : StudyListItem()

    data object DifficultyGuide : StudyListItem()
}
