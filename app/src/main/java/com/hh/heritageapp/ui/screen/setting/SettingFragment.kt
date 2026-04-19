package com.hh.heritageapp.ui.screen.setting

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.hh.heritageapp.R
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
        binding.tvVersion.text = readVersionName()
    }

    override fun listener() {
        binding.rowPrivacy.setOnClickListener {
            openUrl(getString(R.string.settings_privacy_url))
        }
        binding.rowTerms.setOnClickListener {
            openUrl(getString(R.string.settings_terms_url))
        }
        binding.rowContact.setOnClickListener {
            openContactEmail()
        }
    }

    private fun readVersionName(): String {
        val pm = requireContext().packageManager
        val pkg = requireContext().packageName
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).versionName
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, 0).versionName
            } ?: "—"
        } catch (e: PackageManager.NameNotFoundException) {
            Timber.e(e, "readVersionName")
            "—"
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Timber.e(e, "openUrl")
            Toast.makeText(requireContext(), R.string.settings_open_link_error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openContactEmail() {
        val email = getString(R.string.settings_contact_email)
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        }
        try {
            startActivity(Intent.createChooser(intent, getString(R.string.settings_contact)))
        } catch (e: Exception) {
            Timber.e(e, "openContactEmail")
            Toast.makeText(requireContext(), R.string.settings_open_email_error, Toast.LENGTH_SHORT).show()
        }
    }
}
