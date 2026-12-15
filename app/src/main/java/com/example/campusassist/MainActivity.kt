package com.example.campusassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.campusassist.ui.CampusAssistApp
import com.example.campusassist.ui.theme.CampusAssistTheme

/**
 * Main and only Activity of the application, serving as the entry point for Compose UI.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // [UI] Enables edge-to-edge display layout behind system status and navigation bars.
        enableEdgeToEdge()
        setContent {
            CampusAssistTheme {
                // [UI] Root composable housing the app shell, top/bottom bars, navigation drawer, and NavHost.
                CampusAssistApp()
            }
        }
    }
}
