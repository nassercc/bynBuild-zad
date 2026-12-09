package com.zad.dhakireen.core

import android.content.Context
import com.zad.dhakireen.data.content.AssetContentSource
import com.zad.dhakireen.data.content.ContentRepository
import com.zad.dhakireen.data.settings.SettingsStore
import com.zad.dhakireen.data.user.UserDatabase

/** تجميع بسيط للاعتماديات (بدون مكتبة حقن) لتقليل التعقيد. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val contentSource by lazy { AssetContentSource(appContext) }
    val contentRepository by lazy { ContentRepository(contentSource) }
    val userDb by lazy { UserDatabase.build(appContext) }
    val settings by lazy { SettingsStore(appContext) }
}
