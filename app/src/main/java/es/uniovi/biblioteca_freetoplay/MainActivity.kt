package es.uniovi.biblioteca_freetoplay

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import es.uniovi.biblioteca_freetoplay.databinding.ActivityMainBinding

/** 
 * Pantalla principal y única de la app. 
 * Se encarga de la barra de abajo, la de arriba y de pedir permiso para notificaciones la primera vez que entras.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    companion object {
        private const val CHANNEL_ID = "welcome_channel"
        private const val NOTIF_ID = 1001
        private const val PREF_IS_FIRST_LAUNCH = "is_first_launch"
    }

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) showWelcomeNotification()
            markFirstLaunchDone()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.catalogFragment, R.id.wishlistFragment)
        )
        binding.topAppBar.setupWithNavController(navController, appBarConfiguration)
        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.detailFragment || destination.id == R.id.settingsFragment) {
                binding.bottomNavigation.visibility = View.GONE
            } else {
                binding.bottomNavigation.visibility = View.VISIBLE
            }
        }

        binding.topAppBar.inflateMenu(R.menu.top_app_bar)
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            if (menuItem.itemId == R.id.settingsFragment) {
                try {
                    navController.navigate(R.id.action_global_settingsFragment)
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Fallo al navegar: ${e.message}")
                }
                true
            } else {
                false
            }
        }

        handleFirstLaunch()
    }

    private fun handleFirstLaunch() {
        val prefs = (application as FreeToPlayApplication).container.sharedPreferences
        val isFirstLaunch = prefs.getBoolean(PREF_IS_FIRST_LAUNCH, true)

        if (!isFirstLaunch) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    showWelcomeNotification()
                    markFirstLaunchDone()
                }
                else -> requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            showWelcomeNotification()
            markFirstLaunchDone()
        }
    }

    private fun markFirstLaunchDone() {
        val prefs = (application as FreeToPlayApplication).container.sharedPreferences
        prefs.edit().putBoolean(PREF_IS_FIRST_LAUNCH, false).apply()
    }

    private fun showWelcomeNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notif_channel_desc)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_star_filled)
            .setContentTitle(getString(R.string.notif_welcome_title))
            .setContentText(getString(R.string.notif_welcome_text))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(getString(R.string.notif_welcome_big_text))
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(NOTIF_ID, notification)
        } catch (e: SecurityException) {
            android.util.Log.w("MainActivity", "Sin permiso para la notificación: ${e.message}")
        }
    }
}
