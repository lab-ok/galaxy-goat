package com.labok.goat.background

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.Service
import androidx.core.app.ServiceCompat
import com.labok.goat.data.log.LogRepository

/**
 * 상주 알림을 띄운다. 시스템이 멈춘 서비스를 앱이 뒤에 있을 때 되살리면 Android 12+가 이를 막고 예외를 던져 앱이 죽는다.
 * 막히면 기록을 남기고 서비스를 멈춘 뒤 false를 돌려준다. 다시 띄우는 일은 앱 화면이 열릴 때 한다.
 */
fun Service.startForegroundOrStop(id: Int, notification: Notification, type: Int): Boolean = try {
    ServiceCompat.startForeground(this, id, notification, type)
    true
} catch (e: ForegroundServiceStartNotAllowedException) {
    LogRepository.from(this).add("${javaClass.simpleName}: foreground start not allowed, will retry when GOAT opens")
    stopSelf()
    false
}
