package com.play8.videoplayer.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import com.play8.videoplayer.R
import kotlin.system.exitProcess

object AppIconManager {
    private val aliasClasses = listOf(
        "com.play8.videoplayer.ui.MainActivityAlias0",
        "com.play8.videoplayer.ui.MainActivityAlias1",
        "com.play8.videoplayer.ui.MainActivityAlias2",
        "com.play8.videoplayer.ui.MainActivityAlias3",
        "com.play8.videoplayer.ui.MainActivityAlias4",
        "com.play8.videoplayer.ui.MainActivityAlias5",
        "com.play8.videoplayer.ui.MainActivityAlias6",
        "com.play8.videoplayer.ui.MainActivityAlias7"
    )

    val previewDrawables: List<Int> = listOf(
        R.drawable.icon_preview_0,
        R.drawable.icon_preview_1,
        R.drawable.icon_preview_2,
        R.drawable.icon_preview_3,
        R.drawable.icon_preview_4,
        R.drawable.icon_preview_5,
        R.drawable.icon_preview_6,
        R.drawable.icon_preview_7
    )

    fun getCurrentIconIndex(context: Context): Int {
        val pm = context.packageManager
        aliasClasses.forEachIndexed { idx, cls ->
            val state = pm.getComponentEnabledSetting(ComponentName(context, cls))
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return idx
            }
        }
        return 0
    }

    fun switchIconAndRestart(context: Context, newIndex: Int) {
        if (newIndex !in aliasClasses.indices) return
        val appContext = context.applicationContext
        val pm = appContext.packageManager

        // Enable target alias first so launcher never sees zero active entry points
        val targetComponent = ComponentName(appContext, aliasClasses[newIndex])
        pm.setComponentEnabledSetting(
            targetComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        // Disable all other aliases
        aliasClasses.forEachIndexed { idx, cls ->
            if (idx != newIndex) {
                pm.setComponentEnabledSetting(
                    ComponentName(appContext, cls),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }

        // Wait briefly for PackageManager to commit, then relaunch via the new alias and exit
        Handler(Looper.getMainLooper()).postDelayed({
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = targetComponent
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            appContext.startActivity(launchIntent)
            exitProcess(0)
        }, 300L)
    }
}
