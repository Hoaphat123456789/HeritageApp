package com.hh.heritageapp.common.base

import com.hh.app.libbase.common.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class BaseViewModelHerit @Inject constructor() : BaseViewModel() {

}