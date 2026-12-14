package com.manwha.launcher.util

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** True when this app currently holds the default HOME role (launcher utama). */
fun isHomeRoleHeld(context: Context): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && rm.isRoleHeld(RoleManager.ROLE_HOME)
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}

/**
 * Intent that asks the system to make this app the default home app.
 * Returns the HOME settings intent as a fallback (used on some OEMs).
 */
fun homeRoleRequestIntent(context: Context): Intent {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
    } catch (_: Exception) {
        // fall through to settings
    }
    return Intent(Settings.ACTION_HOME_SETTINGS).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
}

fun openHomeSettings(context: Context) {
    try {
        context.startActivity(homeRoleRequestIntent(context))
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            )
        } catch (_: Exception) {
        }
    }
}

fun isNotificationAccessGranted(context: Context): Boolean {
    return try {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_NOTIFICATION_LISTENERS
        )
        enabled != null && enabled.contains(context.packageName)
    } catch (_: Exception) {
        false
    }
}

fun openNotificationAccessSettings(context: Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )
    } catch (_: Exception) {
    }
}

fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

fun openOverlayPermissionSettings(context: Context) {
    try {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + context.packageName)
        ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        } catch (_: Exception) {
        }
    }
}

/** 1.0f normally; 0.0f when the user turned system animations off (reduced motion). */
fun animatorDurationScale(context: Context): Float {
    return try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f)
    } catch (_: Exception) {
        1.0f
    }
}

fun openSystemSettings(context: Context, action: String) {
    try {
        context.startActivity(Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
    } catch (_: Exception) {
    }
}
