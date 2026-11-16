package com.example.whistletranscribe.util

import android.app.Activity
import android.os.Build
import android.view.Display
import android.view.Window

/**
 * Helper to unlock maximum display refresh rate (e.g. 120Hz, 144Hz) across all vendor devices,
 * including vendors like Infinix, Tecno, Xiaomi, Samsung, OnePlus, Oppo, Realme, Vivo, etc.
 *
 * Many vendors lock third-party applications to 60Hz or 90Hz by default to save power.
 * This class queries the display's supported modes, selects the best mode with the highest refresh rate,
 * and configures window attributes (preferredDisplayModeId, preferredRefreshRate, and vendor min/max fields)
 * to instruct SurfaceFlinger and vendor display governors to run the app at maximum refresh rate.
 */
object HighRefreshRateHelper {

    /**
     * Unlocks the maximum display refresh rate for the given [Activity].
     */
    fun unlockHighRefreshRate(activity: Activity) {
        val window = activity.window ?: return
        unlockHighRefreshRate(activity, window)
    }

    /**
     * Unlocks the maximum display refresh rate for the given [window] using display parameters from [activity].
     */
    fun unlockHighRefreshRate(activity: Activity, window: Window) {
        try {
            val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display
            } else {
                @Suppress("DEPRECATION")
                activity.windowManager?.defaultDisplay
            }

            if (display == null) return

            val modes = display.supportedModes
            if (modes.isNullOrEmpty()) return

            val maxRefreshRate = modes.maxOfOrNull { it.refreshRate } ?: return
            if (maxRefreshRate <= 0f) return

            val currentMode = display.mode
            val currentWidth = currentMode?.physicalWidth ?: 0
            val currentHeight = currentMode?.physicalHeight ?: 0

            // Find the display mode with the maximum refresh rate, preferring current/highest resolution
            val bestMode = modes.asSequence()
                .filter { it.refreshRate == maxRefreshRate }
                .maxByOrNull { mode ->
                    val isSameResolution = (currentWidth > 0) && (currentHeight > 0) &&
                            (mode.physicalWidth == currentWidth) && (mode.physicalHeight == currentHeight)
                    val resScore = if (isSameResolution) 1_000_000_000 else 0
                    resScore + (mode.physicalWidth * mode.physicalHeight)
                } ?: return

            val layoutParams = window.attributes
            var changed = false

            // 1. Set preferredDisplayModeId for API 23+
            if (layoutParams.preferredDisplayModeId != bestMode.modeId) {
                layoutParams.preferredDisplayModeId = bestMode.modeId
                changed = true
            }

            // 2. Set preferredRefreshRate for API 21+
            if (layoutParams.preferredRefreshRate != maxRefreshRate) {
                layoutParams.preferredRefreshRate = maxRefreshRate
                changed = true
            }

            // 3. Set vendor-specific / hidden min & max refresh rate fields via reflection
            // Vendor ROMs (Infinix XOS, Tecno HiOS, Xiaomi MIUI/HyperOS, Samsung One UI) often inspect
            // fields such as preferredMinDisplayRefreshRate, preferredMaxDisplayRefreshRate,
            // preferredMinRefreshRate, preferredMaxRefreshRate on WindowManager.LayoutParams.
            val vendorFieldNames = arrayOf(
                "preferredMinDisplayRefreshRate",
                "preferredMaxDisplayRefreshRate",
                "preferredMinRefreshRate",
                "preferredMaxRefreshRate",
            )

            for (fieldName in vendorFieldNames) {
                try {
                    val field = layoutParams.javaClass.getField(fieldName)
                    val currentValue = field[layoutParams] as? Float
                    if (currentValue != maxRefreshRate) {
                        field[layoutParams] = maxRefreshRate
                        changed = true
                    }
                } catch (_: Throwable) {
                    // Field does not exist on this SDK/vendor version, ignore safely
                }
            }

            if (changed) {
                window.attributes = layoutParams
            }
        } catch (_: Throwable) {
            // Safely ignore any display framework exceptions
        }
    }
}
