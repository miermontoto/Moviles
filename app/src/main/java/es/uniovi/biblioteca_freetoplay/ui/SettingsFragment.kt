package es.uniovi.biblioteca_freetoplay.ui

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import es.uniovi.biblioteca_freetoplay.FreeToPlayApplication
import es.uniovi.biblioteca_freetoplay.R
import es.uniovi.biblioteca_freetoplay.databinding.FragmentSettingsBinding

/**
 * Pantalla de ajustes.
 * Deja cambiar el tema claro/oscuro, forzar la descarga de juegos y ver el idioma del móvil.
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = (requireActivity().application as FreeToPlayApplication)
            .container.sharedPreferences

        binding.btnForceUpdate.setOnClickListener {
            prefs.edit().remove("last_sync_timestamp").apply()
            
            val constraints = androidx.work.Constraints.Builder()
                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                .build()
                
            val forceSyncRequest = androidx.work.OneTimeWorkRequestBuilder<es.uniovi.biblioteca_freetoplay.data.worker.SyncWorker>()
                .setConstraints(constraints)
                .build()
                
            androidx.work.WorkManager.getInstance(requireContext()).enqueueUniqueWork(
                "ForceCatalogSync",
                androidx.work.ExistingWorkPolicy.REPLACE,
                forceSyncRequest
            )
            
            Toast.makeText(
                requireContext(),
                getString(R.string.toast_cache_cleared),
                Toast.LENGTH_SHORT
            ).show()
        }

        val isNightModeOn = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        binding.switchTheme.isChecked = isNightModeOn
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("force_dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchNotifications.isChecked = prefs.getBoolean("notifications_enabled", true)
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notifications_enabled", isChecked).apply()
        }

        binding.cardLanguage.setOnClickListener { showLanguageDialog() }

        try {
            val versionName = requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0).versionName
            binding.tvAppVersion.text = versionName
        } catch (e: PackageManager.NameNotFoundException) {
            binding.tvAppVersion.text = getString(R.string.app_version_default)
        }
    }

    private fun showLanguageDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.language_dialog_title))
            .setMessage(getString(R.string.language_dialog_message))
            .setPositiveButton(getString(R.string.language_dialog_button), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
