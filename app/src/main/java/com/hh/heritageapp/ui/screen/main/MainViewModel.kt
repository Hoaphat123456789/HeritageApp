package com.hh.heritageapp.ui.screen.main

import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: HeriRepository
) : BaseViewModelHerit() {

    private val _logoutEvent = MutableSharedFlow<Unit>()
    val logoutEvent: SharedFlow<Unit> = _logoutEvent.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            justSubscribe(
                source = repository.logout(),
                progressType = ProgressType.ProgressDialog
            ).collect {
                _logoutEvent.emit(Unit)
            }
        }
    }

}
