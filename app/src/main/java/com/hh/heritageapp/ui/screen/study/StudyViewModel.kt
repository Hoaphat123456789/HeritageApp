package com.hh.heritageapp.ui.screen.study

import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor() : BaseViewModelHerit() {

    private val _studyItems = MutableStateFlow<List<StudyListItem>>(buildContent())
    val studyItems: StateFlow<List<StudyListItem>> = _studyItems.asStateFlow()

    private fun buildContent(): List<StudyListItem> = buildList {
        add(StudyListItem.Header)
        add(StudyListItem.Stats(knowledgeDepth = 98, lessons = 6))
        add(StudyListItem.FeaturedBanner(title = "Master the Dynamics of Ancient Civilizations"))
        add(StudyListItem.SiteHeader)
        add(StudyListItem.SiteCard("ha_long", "Ha Long Bay", "Natural Heritage", 2, R.drawable.ha_long))
        add(StudyListItem.SiteCard("hoi_an", "Hoi An Ancient Town", "Cultural Heritage", 2, R.drawable.hoi_an))
        add(StudyListItem.SiteCard("my_son", "My Son Sanctuary", "Cultural Heritage", 4, R.drawable.my_son))
        add(StudyListItem.SiteCard("phong_nha", "Phong Nha – Kẻ Bàng", "Natural Heritage", 4, R.drawable.phong_nha))
        add(StudyListItem.SiteCard("hue", "Hue Imperial City", "Cultural Heritage", 2, R.drawable.hue))
        add(StudyListItem.SiteCard("trang_an", "Trang An Landscape", "Mixed Heritage", 4, R.drawable.trang_an))
        add(
            StudyListItem.FeaturedArtifact(
                name = "Golden Dragon Seal",
                subtitle = "DYNASTIC ERA VII • IMPERIAL ARTIFACT",
            ),
        )
        add(StudyListItem.DifficultyGuide)
    }
}
