package com.lastbite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.lastbite.app.motion.LocalReducedMotion
import com.lastbite.app.motion.rememberReducedMotion
import com.lastbite.app.navigation.LastBiteRoot
import com.lastbite.app.theme.LastBiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val reducedMotion = rememberReducedMotion()
            CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                LastBiteTheme {
                    LastBiteRoot()
                }
            }
        }
    }
}
