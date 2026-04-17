package com.hh.heritageapp.ui.screen.history

import android.os.Bundle
import android.view.View
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentHistoryBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryFragment : BaseFragmentHerit<FragmentHistoryBinding, HistoryViewModel>({
    FragmentHistoryBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<HistoryViewModel>
        get() = HistoryViewModel::class.java

    override fun initControl(view: View, savedInstanceState: Bundle?) {
    }

    override fun listener() {
    }
}
