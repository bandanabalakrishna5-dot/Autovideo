package com.autovideocontroller.security

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import com.autovideocontroller.accessibility.AutomationAccessibilityService

object PermissionManager {
    fun isAccessibilityEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return TextUtils.SimpleStringSplitter(':').run { setString(enabled); any { ComponentName.unflattenFromString(it)?.className == AutomationAccessibilityService::class.java.name } }
    }
}
