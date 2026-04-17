package com.hh.heritageapp.ui.screen.rank

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.databinding.ItemChatAiBinding
import com.hh.heritageapp.databinding.ItemChatTypingBinding
import com.hh.heritageapp.databinding.ItemChatUserBinding

class AiChatAdapter : ListAdapter<AiChatMessage, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val TYPE_AI = 0
        private const val TYPE_USER = 1
        private const val TYPE_TYPING = 2
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position).type) {
        AiChatMessage.Type.AI -> TYPE_AI
        AiChatMessage.Type.USER -> TYPE_USER
        AiChatMessage.Type.TYPING -> TYPE_TYPING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_USER -> UserVH(ItemChatUserBinding.inflate(inflater, parent, false))
            TYPE_TYPING -> TypingVH(ItemChatTypingBinding.inflate(inflater, parent, false))
            else -> AiVH(ItemChatAiBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = getItem(position)
        when (holder) {
            is AiVH -> holder.bind(msg)
            is UserVH -> holder.bind(msg)
            is TypingVH -> { /* static view */ }
        }
    }

    // ──────────────────────────────────────────────
    // ViewHolders
    // ──────────────────────────────────────────────

    class AiVH(private val b: ItemChatAiBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(msg: AiChatMessage) {
            b.tvContent.text = msg.content
            b.tvTimestamp.text = msg.timestamp
        }
    }

    class UserVH(private val b: ItemChatUserBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(msg: AiChatMessage) {
            b.tvContent.text = msg.content
            b.tvTimestamp.text = msg.timestamp
        }
    }

    class TypingVH(b: ItemChatTypingBinding) : RecyclerView.ViewHolder(b.root)

    // ──────────────────────────────────────────────

    class DiffCallback : DiffUtil.ItemCallback<AiChatMessage>() {
        override fun areItemsTheSame(a: AiChatMessage, b: AiChatMessage) = a.id == b.id
        override fun areContentsTheSame(a: AiChatMessage, b: AiChatMessage) = a == b
    }
}
