package com.hh.heritageapp.ui.screen.rank

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val type: Type,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
) {
    enum class Type { AI, USER, TYPING }
}
