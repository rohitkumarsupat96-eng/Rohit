package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.notifications.PanchangNotificationScheduler
import com.example.ui.SanatanApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PanchangNotificationScheduler.createChannels(this)
        setContent {
            SanatanApp()
        }
    }
}
