package com.hh.heritageapp.ui.screen.board

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hh.app.libbase.utils.GlideCommons
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.ItemBoardPlayerBinding
import com.hh.heritageapp.databinding.ItemBoardPodiumBinding
import java.text.NumberFormat
import java.util.Locale

class BoardAdapter : ListAdapter<BoardListItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val TYPE_PODIUM = 0
        private const val TYPE_PLAYER = 1
        private val numberFormat = NumberFormat.getNumberInstance(Locale.US)
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is BoardListItem.Podium -> TYPE_PODIUM
        is BoardListItem.PlayerRow -> TYPE_PLAYER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_PODIUM -> PodiumViewHolder(ItemBoardPodiumBinding.inflate(inflater, parent, false))
            else -> PlayerViewHolder(ItemBoardPlayerBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is BoardListItem.Podium -> (holder as PodiumViewHolder).bind(item)
            is BoardListItem.PlayerRow -> (holder as PlayerViewHolder).bind(item)
        }
    }

    class PodiumViewHolder(
        private val binding: ItemBoardPodiumBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BoardListItem.Podium) {
            val ctx = binding.root.context
            val ptsFmt = { pts: Int ->
                ctx.getString(R.string.board_points_fmt, numberFormat.format(pts))
            }
            binding.tvNameRank1.text = item.rank1.username
            binding.tvPointsRank1.text = ptsFmt(item.rank1.points)
            binding.tvNameRank2.text = item.rank2.username
            binding.tvPointsRank2.text = ptsFmt(item.rank2.points)
            binding.tvNameRank3.text = item.rank3.username
            binding.tvPointsRank3.text = ptsFmt(item.rank3.points)
        }
    }

    class PlayerViewHolder(
        private val binding: ItemBoardPlayerBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BoardListItem.PlayerRow) {
            val ctx = binding.root.context
            binding.tvBoardRank.text = item.rank.toString()
            binding.tvBoardUsername.text = if (item.isCurrentUser) {
                ctx.getString(R.string.board_row_you_fmt, item.username)
            } else {
                item.username
            }
            binding.tvBoardInfo.text =
                ctx.getString(R.string.board_row_info_fmt, item.userId, item.level)
            binding.tvBoardPoints.text = numberFormat.format(item.points)
            GlideCommons.loadIntoImageView(ctx, item.resId, binding.ivBoardAvatar)
            if (item.isCurrentUser) {
                binding.root.background =
                    ContextCompat.getDrawable(ctx, R.drawable.bg_board_player_highlight)
                binding.tvBoardUsername.setTextColor(ContextCompat.getColor(ctx, R.color.home_gold))
                binding.tvBoardPoints.setTextColor(ContextCompat.getColor(ctx, R.color.home_gold))
                binding.tvBoardRank.setTextColor(ContextCompat.getColor(ctx, R.color.home_gold))
                binding.ivBoardAvatar.strokeWidth = 4f
                binding.ivBoardAvatar.strokeColor = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.home_gold),
                )
            } else {
                binding.root.background =
                    ContextCompat.getDrawable(ctx, R.drawable.bg_board_player_card)
                binding.tvBoardUsername.setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        R.color.home_text_primary
                    )
                )
                binding.tvBoardPoints.setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        R.color.home_text_primary
                    )
                )
                binding.tvBoardRank.setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        R.color.home_text_primary
                    )
                )
                binding.ivBoardAvatar.strokeWidth = 0f
                binding.ivBoardAvatar.strokeColor = ColorStateList.valueOf(0)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<BoardListItem>() {
        override fun areItemsTheSame(old: BoardListItem, new: BoardListItem): Boolean = when {
            old is BoardListItem.Podium && new is BoardListItem.Podium -> true
            old is BoardListItem.PlayerRow && new is BoardListItem.PlayerRow -> old.rank == new.rank
            else -> false
        }

        override fun areContentsTheSame(old: BoardListItem, new: BoardListItem): Boolean =
            old == new
    }
}
