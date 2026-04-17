package com.hh.heritageapp.ui.screen.home

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.navArgs
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailFragment : BaseFragmentHerit<FragmentDetailBinding, HomeViewModel>({
    FragmentDetailBinding.inflate(it)
}) {

    private val args: DetailFragmentArgs by navArgs()

    override val classTypeOfViewModel: Class<HomeViewModel>
        get() = HomeViewModel::class.java

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        binding.tvDetailTitle.text = args.itemTitle
        binding.tvDetailDesc.text = "Details for item ID: ${args.itemId}"
    }

    override fun listener() {
    }
}
