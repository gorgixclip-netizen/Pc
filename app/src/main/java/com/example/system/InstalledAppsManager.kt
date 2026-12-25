package com.example.system

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.DisplayMetrics
import android.hardware.display.DisplayManager
import android.view.Display
import com.example.model.AppLaunchMode
import com.example.model.AppLaunchResult
import com.example.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsManager(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val myPkg = context.packageName
        resolved
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != myPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val actInfo = info.activityInfo
                val appInfo = actInfo.applicationInfo
                val label = runCatching { info.loadLabel(pm).toString() }
                    .getOrDefault(actInfo.packageName)
                val iconBmp = runCatching {
                    val drawable = info.loadIcon(pm)
                    drawableToBitmap(drawable, 96)
                }.getOrNull()
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val supportsResizeable = isActivityResizeable(actInfo.applicationInfo)
                InstalledAppInfo(
                    label = label,
                    packageName = actInfo.packageName,
                    activityName = actInfo.name,
                    iconBitmap = iconBmp,
                    supportsResizeable = supportsResizeable,
                    isSystemApp = isSystem,
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun isActivityResizeable(appInfo: ApplicationInfo): Boolean {
        // On Android 7+ apps targeting API 24+ default to resizeable in multi-window unless opted out.
        return appInfo.targetSdkVersion >= Build.VERSION_CODES.N
    }

    fun launchApp(app: InstalledAppInfo, mode: AppLaunchMode): AppLaunchResult {
        val launchIntent = pm.getLaunchIntentForPackage(app.packageName)
            ?: return AppLaunchResult.Failed("${app.label} অ্যাপটি সরাসরি খোলার অনুমতি পাওয়া যায়নি।")

        return when (mode) {
            AppLaunchMode.FREEFORM_WINDOW -> tryFreeformLaunch(app, launchIntent)
            AppLaunchMode.SPLIT_ADJACENT -> tryAdjacentLaunch(app, launchIntent)
            AppLaunchMode.STANDARD_TASK -> tryStandardLaunch(app, launchIntent)
        }
    }

    private fun tryFreeformLaunch(app: InstalledAppInfo, baseIntent: Intent): AppLaunchResult {
        return try {
            val metrics = DisplayMetrics()
            val dm = context.getSystemService(DisplayManager::class.java)
            @Suppress("DEPRECATION")
            dm?.getDisplay(Display.DEFAULT_DISPLAY)?.getRealMetrics(metrics)
            val screenW = metrics.widthPixels.coerceAtLeast(800)
            val screenH = metrics.heightPixels.coerceAtLeast(480)
            val left = (screenW * 0.14f).toInt()
            val top = (screenH * 0.08f).toInt()
            val right = (screenW * 0.86f).toInt()
            val bottom = (screenH * 0.84f).toInt()

            val intent = Intent(baseIntent).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            }
            val options = ActivityOptions.makeBasic()
            options.setLaunchBounds(Rect(left, top, right, bottom))
            context.startActivity(intent, options.toBundle())

            val note = if (app.supportsResizeable) {
                "${app.label} উইন্ডো বাউন্ডসসহ খোলা হয়েছে। যদি ফুল-স্ক্রিন হয়ে যায়, Developer Options থেকে 'Enable freeform windows' চালু করুন।"
            } else {
                "${app.label} স্বাধীন Freeform উইন্ডো সম্পূর্ণ সমর্থন করে না; Android এটি নিজস্ব মোডে খুলেছে।"
            }
            AppLaunchResult.Launched(
                modeUsed = "Freeform Bounds",
                noteBn = note,
                showGuidance = true,
            )
        } catch (_: Exception) {
            tryAdjacentLaunch(app, baseIntent)
        }
    }

    private fun tryAdjacentLaunch(app: InstalledAppInfo, baseIntent: Intent): AppLaunchResult {
        return try {
            val intent = Intent(baseIntent).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
            }
            context.startActivity(intent)
            AppLaunchResult.Launched(
                modeUsed = "Split / Adjacent",
                noteBn = "${app.label} পাশাপাশি Split/Adjacent মোডে খোলার চেষ্টা করা হয়েছে (Split-Screen সক্রিয় থাকলে সবচেয়ে ভালো কাজ করে)।",
                showGuidance = !app.supportsResizeable,
            )
        } catch (_: Exception) {
            tryStandardLaunch(app, baseIntent)
        }
    }

    private fun tryStandardLaunch(app: InstalledAppInfo, baseIntent: Intent): AppLaunchResult {
        return try {
            val intent = Intent(baseIntent).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            AppLaunchResult.Launched(
                modeUsed = "Standard Task",
                noteBn = "${app.label} Android-এর স্বাভাবিক টাস্কে খোলা হয়েছে।",
                showGuidance = false,
            )
        } catch (e: Exception) {
            AppLaunchResult.Failed("${app.label} খুলতে সমস্যা হয়েছে: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, targetSizePx, targetSizePx, true)
        }
        val bitmap = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
