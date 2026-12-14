package com.zhejiao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.zhejiao.app.ui.App
import com.zhejiao.app.ui.ZhejiaoTheme
import com.zhejiao.app.ui.skinColor

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by vm.themeMode.collectAsState()
            val skin by vm.skin.collectAsState()
            val dark = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            ZhejiaoTheme(darkTheme = dark, primary = skinColor(skin)) {
                App(vm)
            }
        }
    }
}
