package com.labok.goat.background

import android.app.Application
import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.Service
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.labok.goat.data.appsize.AppDensityNotifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowService

/** 상주 알림을 띄우려 하면 시스템처럼 막는 서비스. */
@Implements(Service::class)
class BlockedForeground : ShadowService() {
    @Implementation
    override fun startForeground(id: Int, notification: Notification?, type: Int) {
        throw ForegroundServiceStartNotAllowedException("blocked")
    }
}

/** 시스템이 상주 서비스 시작을 막았을 때(Android 12+): 앱이 죽지 않고 서비스만 멈추며, 화면이 열리면 다시 띄운다. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], shadows = [BlockedForeground::class])
class ForegroundBlockedTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    private fun started() = generateSequence { shadowOf(app).nextStartedService }.mapNotNull { it.component?.className }.toList()

    @Test fun goatServiceStopsInsteadOfCrashingAndResumes() {
        AppDensityNotifier.setEnabled(app, true)
        val c = Robolectric.buildService(GoatService::class.java)
        c.create()
        assertTrue(shadowOf(c.get()).isStoppedBySelf)
        assertEquals(Service.START_NOT_STICKY, c.get().onStartCommand(null, 0, 1))
        c.destroy()

        started()
        GoatService.resume(app)
        assertEquals(listOf(GoatService::class.java.name), started())
    }

    @Test fun goatServiceIsNotRestartedWhenNothingIsOn() {
        AppDensityNotifier.setEnabled(app, false)
        started()
        GoatService.resume(app)
        assertEquals(emptyList<String>(), started())
    }

    @Test fun foldWatchStopsInsteadOfCrashing() {
        val c = Robolectric.buildService(FoldWatchService::class.java)
        c.create()
        assertTrue(shadowOf(c.get()).isStoppedBySelf)
        assertEquals(Service.START_NOT_STICKY, c.get().onStartCommand(null, 0, 1))
        c.destroy()
    }
}
