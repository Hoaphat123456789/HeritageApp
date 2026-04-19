package com.hh.heritageapp.ui.screen.study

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
class StudyViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BaseViewModelHerit() {

    private val _studyItems = MutableStateFlow<List<StudyListItem>>(buildContent())
    val studyItems: StateFlow<List<StudyListItem>> = _studyItems.asStateFlow()

    private fun buildContent(): List<StudyListItem> {
        val c = context
        return buildList {
            add(StudyListItem.Header)
            add(StudyListItem.Stats(knowledgeDepth = 98, lessons = 6))
            add(
                StudyListItem.FeaturedBanner(
                    title = c.getString(R.string.master_the_dynamics_of_ancient_civilizations),
                ),
            )
            add(StudyListItem.SiteHeader)
            add(
                StudyListItem.SiteCard(
                    "ha_long",
                    c.getString(R.string.study_site_ha_long_name),
                    c.getString(R.string.study_heritage_type_natural),
                    2,
                    R.drawable.ha_long,
                ),
            )
            add(
                StudyListItem.SiteCard(
                    "hoi_an",
                    c.getString(R.string.study_site_hoi_an_name),
                    c.getString(R.string.study_heritage_type_cultural),
                    2,
                    R.drawable.hoi_an,
                ),
            )
            add(
                StudyListItem.SiteCard(
                    "my_son",
                    c.getString(R.string.study_site_my_son_name),
                    c.getString(R.string.study_heritage_type_cultural),
                    4,
                    R.drawable.my_son,
                ),
            )
            add(
                StudyListItem.SiteCard(
                    "phong_nha",
                    c.getString(R.string.study_site_phong_nha_name),
                    c.getString(R.string.study_heritage_type_natural),
                    4,
                    R.drawable.phong_nha,
                ),
            )
            add(
                StudyListItem.SiteCard(
                    "hue",
                    c.getString(R.string.study_site_hue_name),
                    c.getString(R.string.study_heritage_type_cultural),
                    2,
                    R.drawable.hue,
                ),
            )
            add(
                StudyListItem.SiteCard(
                    "trang_an",
                    c.getString(R.string.study_site_trang_an_name),
                    c.getString(R.string.study_heritage_type_mixed),
                    4,
                    R.drawable.trang_an,
                ),
            )
            add(
                StudyListItem.FeaturedArtifact(
                    name = c.getString(R.string.study_featured_artifact_name),
                    subtitle = c.getString(R.string.study_featured_artifact_subtitle),
                ),
            )
            add(StudyListItem.DifficultyGuide)
        }
    }
}
