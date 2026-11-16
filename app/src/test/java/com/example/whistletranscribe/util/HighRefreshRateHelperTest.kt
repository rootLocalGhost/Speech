package com.example.whistletranscribe.util

import android.app.Activity
import android.view.Window
import org.junit.Assert.assertNotNull
import org.junit.Test

class HighRefreshRateHelperTest {

    @Test
    fun highRefreshRateHelper_isSingletonObject() {
        assertNotNull(HighRefreshRateHelper)
    }

    @Test
    fun unlockHighRefreshRate_nullWindow_doesNotCrash() {
        val dummyActivity = DummyActivity(windowToReturn = null)
        HighRefreshRateHelper.unlockHighRefreshRate(dummyActivity)
    }

    private class DummyActivity(private val windowToReturn: Window?) : Activity() {
        override fun getWindow(): Window? = windowToReturn
    }
}
