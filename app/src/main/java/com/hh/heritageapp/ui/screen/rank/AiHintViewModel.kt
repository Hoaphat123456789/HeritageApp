package com.hh.heritageapp.ui.screen.rank

import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.request.ChatRequest
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiHintViewModel @Inject constructor(
    private val repository: HeriRepository,
) : BaseViewModelHerit() {

    fun sendChatMessage(
        message: String,
        locationId: Int?,
        onReply: (String) -> Unit,
    ) {
        viewModelScope.launch {
            val text = runCatching {
                justSubscribe(
                    source = repository.chat(
                        ChatRequest(type = "mobile", message = message, locationId = locationId),
                    ),
                    progressType = ProgressType.NoProgress,
                ).first()
            }.getOrNull()?.reply.orEmpty().trim()
            onReply(text)
        }
    }
}
