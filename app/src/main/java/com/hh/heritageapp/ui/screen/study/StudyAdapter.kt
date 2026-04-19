package com.hh.heritageapp.ui.screen.study

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hh.app.libbase.utils.GlideCommons
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.ItemStudyArtifactBinding
import com.hh.heritageapp.databinding.ItemStudyBannerBinding
import com.hh.heritageapp.databinding.ItemStudyDifficultyBinding
import com.hh.heritageapp.databinding.ItemStudyHeaderBinding
import com.hh.heritageapp.databinding.ItemStudySiteCardBinding
import com.hh.heritageapp.databinding.ItemStudySiteHeaderBinding
import com.hh.heritageapp.databinding.ItemStudyStatsBinding

class StudyAdapter(
    private val onBeginDeepDive: () -> Unit = {},
    private val onViewAll: () -> Unit = {},
) : ListAdapter<StudyListItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_STATS = 1
        const val TYPE_BANNER = 2
        const val TYPE_SITE_HEADER = 3
        const val TYPE_SITE_CARD = 4
        const val TYPE_ARTIFACT = 5
        const val TYPE_DIFFICULTY = 6
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is StudyListItem.Header -> TYPE_HEADER
        is StudyListItem.Stats -> TYPE_STATS
        is StudyListItem.FeaturedBanner -> TYPE_BANNER
        is StudyListItem.SiteHeader -> TYPE_SITE_HEADER
        is StudyListItem.SiteCard -> TYPE_SITE_CARD
        is StudyListItem.FeaturedArtifact -> TYPE_ARTIFACT
        is StudyListItem.DifficultyGuide -> TYPE_DIFFICULTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(ItemStudyHeaderBinding.inflate(inf, parent, false))
            TYPE_STATS -> StatsVH(ItemStudyStatsBinding.inflate(inf, parent, false))
            TYPE_BANNER -> BannerVH(ItemStudyBannerBinding.inflate(inf, parent, false))
            TYPE_SITE_HEADER -> SiteHeaderVH(ItemStudySiteHeaderBinding.inflate(inf, parent, false))
            TYPE_SITE_CARD -> SiteCardVH(ItemStudySiteCardBinding.inflate(inf, parent, false))
            TYPE_ARTIFACT -> ArtifactVH(ItemStudyArtifactBinding.inflate(inf, parent, false))
            else -> DifficultyVH(ItemStudyDifficultyBinding.inflate(inf, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is StudyListItem.Header -> Unit
            is StudyListItem.Stats -> (holder as StatsVH).bind(item)
            is StudyListItem.FeaturedBanner -> (holder as BannerVH).bind(item)
            is StudyListItem.SiteHeader -> (holder as SiteHeaderVH).bind()
            is StudyListItem.SiteCard -> (holder as SiteCardVH).bind(item)
            is StudyListItem.FeaturedArtifact -> (holder as ArtifactVH).bind(item)
            is StudyListItem.DifficultyGuide -> Unit
        }
    }

    // ── ViewHolders ──────────────────────────────────────────────────────────

    inner class HeaderVH(binding: ItemStudyHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class StatsVH(private val b: ItemStudyStatsBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: StudyListItem.Stats) {
            val ctx = b.root.context
            b.tvStudyKnowledge.text =
                ctx.getString(R.string.study_knowledge_percent_fmt, item.knowledgeDepth)
            b.tvStudyLessons.text = item.lessons.toString()
        }
    }

    inner class BannerVH(private val b: ItemStudyBannerBinding) :
        RecyclerView.ViewHolder(b.root) {

        init {
            b.tvBannerCta.setOnClickListener { onBeginDeepDive() }
        }

        fun bind(item: StudyListItem.FeaturedBanner) {
            b.tvBannerTitle.text = item.title
        }
    }

    inner class SiteHeaderVH(private val b: ItemStudySiteHeaderBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind() {
            b.tvStudySiteViewAll.setOnClickListener { onViewAll() }
        }
    }

    inner class SiteCardVH(private val b: ItemStudySiteCardBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: StudyListItem.SiteCard) {
            val ctx = b.root.context
            b.tvStudySiteName.text = item.name
            b.tvStudySiteType.text = item.type
            b.tvStudySiteLevel.text = ctx.getString(R.string.study_site_level_fmt, item.level)
            GlideCommons.loadIntoImageView(ctx, item.resId, b.ivStudySiteImage)
        }
    }

    inner class ArtifactVH(private val b: ItemStudyArtifactBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: StudyListItem.FeaturedArtifact) {
            b.tvArtifactName.text = item.name
            b.tvArtifactSubtitle.text = item.subtitle
        }
    }

    inner class DifficultyVH(binding: ItemStudyDifficultyBinding) :
        RecyclerView.ViewHolder(binding.root)

    // ── SpanSizeLookup helper ────────────────────────────────────────────────

    fun buildSpanSizeLookup(spanCount: Int) = object : GridLayoutManager.SpanSizeLookup() {
        override fun getSpanSize(position: Int): Int =
            if (getItemViewType(position) == TYPE_SITE_CARD) 1 else spanCount
    }

    // ── DiffCallback ─────────────────────────────────────────────────────────

    class DiffCallback : DiffUtil.ItemCallback<StudyListItem>() {
        override fun areItemsTheSame(old: StudyListItem, new: StudyListItem): Boolean = when {
            old is StudyListItem.SiteCard && new is StudyListItem.SiteCard -> old.id == new.id
            old::class == new::class -> true
            else -> false
        }

        override fun areContentsTheSame(old: StudyListItem, new: StudyListItem): Boolean = old == new
    }
}
