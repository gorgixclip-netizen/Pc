package com.example.system

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.example.model.PermissionId
import com.example.model.PermissionItem

class PermissionStatusManager(private val context: Context) {

    fun checkAllPermissions(detectedAppCount: Int): List<PermissionItem> {
        return listOf(
            PermissionItem(
                id = PermissionId.OVERLAY,
                title = "Display Over Other Apps",
                subtitleBn = "অন্য অ্যাপের ওপর ফ্লোটিং কন্ট্রোল ও মিনিমাইজড উইন্ডো দেখাতে সহায়তা করে",
                isGranted = Settings.canDrawOverlays(context),
                statusNoteBn = if (Settings.canDrawOverlays(context)) "অনুমোদিত" else "Settings থেকে চালু করুন",
            ),
            PermissionItem(
                id = PermissionId.USAGE_ACCESS,
                title = "Usage Access",
                subtitleBn = "সিস্টেমের রানিং ও রিসেন্ট অ্যাপ ব্যবহারের তথ্য যাচাই করার অনুমতি",
                isGranted = hasUsageStatsPermission(),
                statusNoteBn = if (hasUsageStatsPermission()) "অনুমোদিত" else "Usage Access চালু করুন",
            ),
            PermissionItem(
                id = PermissionId.ACCESSIBILITY,
                title = "Accessibility Permission",
                subtitleBn = "উন্নত উইন্ডো কন্ট্রোল ও অ্যাক্সেসিবিলিটি শর্টকাট সুবিধা (ঐচ্ছিক)",
                isGranted = hasAccessibilityEnabled(),
                statusNoteBn = if (hasAccessibilityEnabled()) "সার্ভিস চালু আছে" else "ম্যানুয়ালি চালু করতে হয়",
            ),
            PermissionItem(
                id = PermissionId.NOTIFICATION_ACCESS,
                title = "Notification Access",
                subtitleBn = "সিস্টেম ট্রে ও নোটিফিকেশন সিঙ্কের জন্য প্রয়োজনীয় অনুমতি",
                isGranted = hasNotificationAccess(),
                statusNoteBn = if (hasNotificationAccess()) "অনুমোদিত" else "Notification Access চালু করুন",
            ),
            PermissionItem(
                id = PermissionId.WRITE_SETTINGS,
                title = "Orientation & System Control",
                subtitleBn = "স্ক্রিন রোটেশন ও ব্রাইটনেস সরাসরি নিয়ন্ত্রণ করার অনুমতি",
                isGranted = Settings.System.canWrite(context),
                statusNoteBn = if (Settings.System.canWrite(context)) "অনুমোদিত" else "Modify System Settings চালু করুন",
            ),
            PermissionItem(
                id = PermissionId.APP_VISIBILITY,
                title = "App Discovery & Visibility",
                subtitleBn = "Android Manifest <queries> দিয়ে ফোনের Installed Apps শনাক্ত করা",
                isGranted = detectedAppCount > 0,
                statusNoteBn = "$detectedAppCount টি অ্যাপ শনাক্ত হয়েছে",
                actionLabel = "App Info",
            ),
            PermissionItem(
                id = PermissionId.BATTERY_OPTIMIZATION,
                title = "Background Running",
                subtitleBn = "PC Mode সক্রিয় রাখার সময় ব্যাকগ্রাউন্ডে অ্যাপ বন্ধ হওয়া প্রতিরোধ করে",
                isGranted = isIgnoringBatteryOptimizations(),
                statusNoteBn = if (isIgnoringBatteryOptimizations()) "Unrestricted" else "Battery Optimization বন্ধ করুন",
            ),
        )
    }

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun hasNotificationAccess(): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    fun hasAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabledServices.contains(context.packageName, ignoreCase = true)
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openPermissionSettings(id: PermissionId): Boolean {
        val pkgUri = Uri.parse("package:${context.packageName}")
        val intent = when (id) {
            PermissionId.OVERLAY -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri)
            PermissionId.USAGE_ACCESS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            PermissionId.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            PermissionId.NOTIFICATION_ACCESS -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            PermissionId.WRITE_SETTINGS -> Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, pkgUri)
            PermissionId.APP_VISIBILITY -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
            PermissionId.BATTERY_OPTIMIZATION -> {
                if (isIgnoringBatteryOptimizations()) {
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                } else {
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri)
                }
            }
        }
        return launchSettingsIntentSafely(intent)
    }

    fun openDeveloperOptions(): Boolean {
        return launchSettingsIntentSafely(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            || launchSettingsIntentSafely(Intent(Settings.ACTION_SETTINGS))
    }

    fun openWifiSettings(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            launchSettingsIntentSafely(Intent(Settings.Panel.ACTION_WIFI))
                || launchSettingsIntentSafely(Intent(Settings.ACTION_WIFI_SETTINGS))
        } else {
            launchSettingsIntentSafely(Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openBluetoothSettings(): Boolean {
        return launchSettingsIntentSafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openDisplaySettings(): Boolean {
        return launchSettingsIntentSafely(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName"),
        )
        return launchSettingsIntentSafely(intent)
    }

    private fun launchSettingsIntentSafely(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
