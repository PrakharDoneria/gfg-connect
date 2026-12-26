package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil.Coil
import com.example.data.remote.NetworkClient
import com.example.di.AppContainer
import com.example.ui.navigation.GfgConnectApp
import com.example.ui.theme.GfgConnectTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Install custom ImageLoader that sniffs MIME types for GfG auth/profile photos
        Coil.setImageLoader(NetworkClient.createImageLoader(applicationContext))
        enableEdgeToEdge()
        setContent {
            GfgConnectTheme {
                GfgConnectApp(container = container)
            }
        }
    }
}
