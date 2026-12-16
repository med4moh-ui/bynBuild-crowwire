package com.crowwire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.crowwire.ui.navigation.CrowWireNavHost
import com.crowwire.ui.theme.CrowWireTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrowWireTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                    CrowWireNavHost()
                }
            }
        }
    }
}
