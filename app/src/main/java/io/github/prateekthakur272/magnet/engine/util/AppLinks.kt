package io.github.prateekthakur272.magnet.engine.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

object AppLinks {
    const val APP_NAME = "Magnet"
    const val VENDOR = "Prateek Thakur"
    const val HANDLE = "@prateekthakur272"
    const val REPOSITORY = "https://github.com/prateekthakur272/Magnet"
    const val DEVELOPER_URL = "https://github.com/prateekthakur272"
    const val MORE_APPS_URL = "https://prateekthakur272.github.io/github-marketplace/"
    const val RELEASES_URL = "$REPOSITORY/releases/latest"
    const val ISSUES_URL = "$REPOSITORY/issues/new"

    data class AppVersionInfo(
        val versionName: String,
        val versionCode: Long,
    ) {
        val display: String get() = "v$versionName"
        val full: String get() = "$versionName ($versionCode)"
    }

    fun getAppVersion(context: Context): AppVersionInfo {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            AppVersionInfo(
                versionName = info.versionName ?: "1.0",
                versionCode = code,
            )
        }.getOrElse { AppVersionInfo(versionName = "1.0", versionCode = 1L) }
    }

    fun buildIssueUrl(context: Context, title: String = ""): String {
        val version = getAppVersion(context)
        val body = buildList {
            add("**What happened?**")
            add("")
            add("")
            add("**What did you expect?**")
            add("")
            add("")
            add("**Steps to reproduce**")
            add("1. ")
            add("2. ")
            add("3. ")
            add("")
            add("---")
            add("**Environment**")
            add("- $APP_NAME ${version.full}")
            add("- Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            add("- Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            add("")
        }.joinToString("\n")

        return Uri.parse(ISSUES_URL).buildUpon()
            .apply {
                if (title.isNotEmpty()) appendQueryParameter("title", title)
                appendQueryParameter("body", body)
            }
            .build()
            .toString()
    }

    fun openUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
