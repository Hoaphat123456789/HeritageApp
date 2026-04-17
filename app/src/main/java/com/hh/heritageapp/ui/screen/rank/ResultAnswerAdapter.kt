package com.hh.heritageapp.ui.screen.rank

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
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
            binding.tvActualName.text = item.actualName
            binding.tvGuessedName.text = if (item.guessedName.isBlank()) {
                "Bạn đoán: (bỏ qua)"
            } else {
                "Bạn đoán: ${item.guessedName}"
            }

            if (item.isCorrect) {
                binding.tvResultIcon.text = "✓"
                binding.tvResultIcon.setTextColor(0xFF4CAF50.toInt())
                binding.tvScoreBadge.text = "+1"
                binding.tvScoreBadge.visibility = android.view.View.VISIBLE
            } else {
                binding.tvResultIcon.text = "✗"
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
