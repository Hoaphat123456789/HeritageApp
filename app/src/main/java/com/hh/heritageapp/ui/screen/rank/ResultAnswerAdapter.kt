package com.hh.heritageapp.ui.screen.rank

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.ItemResultAnswerBinding

data class ResultAnswerItem(
    val actualName: String,
    val guessedName: String,
    val isCorrect: Boolean,
)

class ResultAnswerAdapter(
    private val items: List<ResultAnswerItem>,
) : RecyclerView.Adapter<ResultAnswerAdapter.VH>() {

    inner class VH(private val binding: ItemResultAnswerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ResultAnswerItem) {
            val ctx = binding.root.context
            binding.tvActualName.text = item.actualName
            binding.tvGuessedName.text = if (item.guessedName.isBlank()) {
                ctx.getString(R.string.result_guess_skipped)
            } else {
                ctx.getString(R.string.result_guess_fmt, item.guessedName)
            }

            if (item.isCorrect) {
                binding.tvResultIcon.text = ctx.getString(R.string.result_icon_check)
                binding.tvResultIcon.setTextColor(0xFF4CAF50.toInt())
                binding.tvScoreBadge.text = ctx.getString(R.string.result_badge_plus_one)
                binding.tvScoreBadge.visibility = android.view.View.VISIBLE
            } else {
                binding.tvResultIcon.text = ctx.getString(R.string.result_icon_cross)
                binding.tvResultIcon.setTextColor(0xFFEF5350.toInt())
                binding.tvScoreBadge.visibility = android.view.View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemResultAnswerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size
}
