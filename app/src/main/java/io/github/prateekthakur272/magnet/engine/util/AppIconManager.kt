package io.github.prateekthakur272.magnet.engine.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import io.github.prateekthakur272.magnet.domain.model.AppIcon

object AppIconManager {

    fun getEnabledIcons(context: Context): Set<AppIcon> {
        val pm = context.packageManager
        val pkg = context.packageName
        val enabled = linkedSetOf<AppIcon>()
        for (icon in AppIcon.entries) {
            val state = pm.getComponentEnabledSetting(ComponentName(pkg, icon.aliasClassName))
            val isEnabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == AppIcon.DEFAULT)
            if (isEnabled) {
                enabled.add(icon)
            }
        }
        return enabled.ifEmpty { setOf(AppIcon.DEFAULT) }
    }

    fun getActiveIcon(context: Context): AppIcon = getEnabledIcons(context).first()

    fun setIconEnabled(context: Context, target: AppIcon, enabled: Boolean): Set<AppIcon> {
        val current = getEnabledIcons(context)
        if (!enabled && target in current && current.size <= 1) {
            return current
        }
        val pm = context.packageManager
        val pkg = context.packageName
        val desiredState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        val component = ComponentName(pkg, target.aliasClassName)
        if (pm.getComponentEnabledSetting(component) != desiredState) {
            pm.setComponentEnabledSetting(
                component,
                desiredState,
                PackageManager.DONT_KILL_APP,
            )
        }
        return getEnabledIcons(context)
    }

    fun setEnabledIcons(context: Context, targets: Set<AppIcon>): Set<AppIcon> {
        val safeTargets = targets.ifEmpty { setOf(AppIcon.DEFAULT) }
        val pm = context.packageManager
        val pkg = context.packageName
        for (icon in AppIcon.entries) {
            val desiredState = if (icon in safeTargets) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            val component = ComponentName(pkg, icon.aliasClassName)
            if (pm.getComponentEnabledSetting(component) != desiredState) {
                pm.setComponentEnabledSetting(
                    component,
                    desiredState,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
        return safeTargets
    }
}
