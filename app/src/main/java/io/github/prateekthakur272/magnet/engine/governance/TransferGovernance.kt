package io.github.prateekthakur272.magnet.engine.governance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.di.ApplicationScope
import io.github.prateekthakur272.magnet.domain.model.AppSettings
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import io.github.prateekthakur272.magnet.engine.storage.StorageGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

data class GovernanceState(
    val isOnline: Boolean = true,
    val isWifi: Boolean = false,
    val isCharging: Boolean = false,
    val freeSpaceBytes: Long = 0L,
    val blockingReason: PauseReason? = null,
)

@Singleton
class TransferGovernance @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val storageGuard: StorageGuard,
    settingsRepository: SettingsRepository,
    @ApplicationScope appScope: CoroutineScope,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val isOnline = MutableStateFlow(checkOnline())
    private val isWifi = MutableStateFlow(checkWifi())
    private val isCharging = MutableStateFlow(checkCharging())

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refreshNetwork()
        override fun onLost(network: Network) = refreshNetwork()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refreshNetwork()
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            isCharging.value = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
    }

    init {
        runCatching { connectivityManager.registerDefaultNetworkCallback(networkCallback) }
        runCatching {
            context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }
    }

    val state: StateFlow<GovernanceState> = combine(
        isOnline,
        isWifi,
        isCharging,
        settingsRepository.observeSettings(),
    ) { online, wifi, charging, settings ->
        GovernanceState(
            isOnline = online,
            isWifi = wifi,
            isCharging = charging,
            freeSpaceBytes = storageGuard.availableBytes(),
            blockingReason = computeBlockingReason(online, wifi, charging, settings),
        )
    }.stateIn(
        scope = appScope,
        started = SharingStarted.Eagerly,
        initialValue = GovernanceState(
            isOnline = isOnline.value,
            isWifi = isWifi.value,
            isCharging = isCharging.value,
            freeSpaceBytes = storageGuard.availableBytes(),
        ),
    )

    private fun computeBlockingReason(
        online: Boolean,
        wifi: Boolean,
        charging: Boolean,
        settings: AppSettings,
    ): PauseReason? = when {
        !online -> PauseReason.OFFLINE
        !storageGuard.hasEnoughSpace(null) -> PauseReason.STORAGE_FULL
        settings.wifiOnly && !wifi -> PauseReason.WIFI_ONLY
        settings.chargingOnly && !charging -> PauseReason.CHARGING_ONLY
        settings.scheduleEnabled && !isWithinSchedule(settings.scheduleStartHour, settings.scheduleEndHour) ->
            PauseReason.SCHEDULE
        else -> null
    }

    private fun isWithinSchedule(startHour: Int, endHour: Int): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (startHour <= endHour) {
            hour in startHour until endHour
        } else {
            // Wraps midnight (e.g. 22:00 to 06:00)
            hour >= startHour || hour < endHour
        }
    }

    private fun refreshNetwork() {
        isOnline.value = checkOnline()
        isWifi.value = checkWifi()
    }

    private fun checkOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun checkWifi(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    private fun checkCharging(): Boolean {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    }
}
