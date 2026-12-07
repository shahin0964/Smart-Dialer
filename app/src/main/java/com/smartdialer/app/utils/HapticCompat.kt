package com.smartdialer.app.utils

import android.os.Build
import android.view.HapticFeedbackConstants

/**
 * Haptic constants that work on every Android version.
 * HapticFeedbackConstants.CONFIRM / REJECT only exist on Android 11 (API 30)+;
 * on older phones they silently do nothing, so we fall back to equivalents.
 */
object HapticCompat {
    val CONFIRM: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }

    val REJECT: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
}
