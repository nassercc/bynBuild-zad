package com.zad.dhakireen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zad.dhakireen.data.settings.Settings
import com.zad.dhakireen.data.settings.ThemeMode
import com.zad.dhakireen.ui.boot.BootScreen
import com.zad.dhakireen.ui.boot.BootViewModel
import com.zad.dhakireen.ui.theme.ZadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ZadApp).container
        setContent {
            val settings by container.settings.settings.collectAsState(initial = Settings())
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            ZadTheme(dark = dark) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val vm: BootViewModel = viewModel(
                        factory = viewModelFactory { initializer { BootViewModel(container.contentRepository) } }
                    )
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        BootScreen(vm, Modifier.safeDrawingPadding())
                    }
                }
            }
        }
    }
}
