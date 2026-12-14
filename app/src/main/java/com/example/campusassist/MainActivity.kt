package com.example.campusassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.campusassist.ui.CampusAssistApp
import com.example.campusassist.ui.theme.CampusAssistTheme

/** Single-activity app: every screen is a composable destination in the NavHost. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusAssistTheme {
                CampusAssistApp()
            }
        }
    }
}
