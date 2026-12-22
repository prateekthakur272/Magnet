package io.github.prateekthakur272.magnet

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import io.github.prateekthakur272.magnet.app.navigation.MagnetNavHost
import io.github.prateekthakur272.magnet.app.theme.MagnetTheme
import io.github.prateekthakur272.magnet.engine.share.ShareLinkParser
import io.github.prateekthakur272.magnet.service.DownloadNotificationHelper

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val incomingLink = mutableStateOf<String?>(null)
    private val openDownloadId = mutableStateOf<String?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Permission handled gracefully; notifications are optional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        handleIntent(intent)
        setContent {
            MagnetTheme {
                MagnetNavHost(
                    incomingLink = incomingLink.value,
                    onIncomingLinkConsumed = { incomingLink.value = null },
                    openDownloadId = openDownloadId.value,
                    onOpenDownloadIdConsumed = { openDownloadId.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        ShareLinkParser.extractLink(intent)?.let { link ->
            incomingLink.value = link
        }
        intent?.getStringExtra(DownloadNotificationHelper.EXTRA_OPEN_DOWNLOAD_ID)
            ?.takeIf { it.isNotBlank() }
            ?.let { id ->
                openDownloadId.value = id
            }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
