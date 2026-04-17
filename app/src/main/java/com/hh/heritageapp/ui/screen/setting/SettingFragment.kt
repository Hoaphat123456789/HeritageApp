package com.hh.heritageapp.ui.screen.setting

import android.os.Bundle
import android.view.View
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentSettingBinding
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class SettingFragment : BaseFragmentHerit<FragmentSettingBinding, SettingViewModel>({
    FragmentSettingBinding.inflate(
        it
    )
}) {


    override val classTypeOfViewModel: Class<SettingViewModel>
        get() = SettingViewModel::class.java


    override fun initControl(view: View, savedInstanceState: Bundle?) {
        Timber.d("SettingFragment initControl")
    }

    override fun listener() {
    }

}

