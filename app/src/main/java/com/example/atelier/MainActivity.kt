package com.example.atelier

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.atelier.ui.theme.AtelierTheme
import com.example.atelier.uicontroller.AtelierApp

// Activity tunggal aplikasi; seluruh tampilan dibuat dengan Jetpack Compose
class MainActivity : ComponentActivity() {
    // Mengaktifkan tampilan edge-to-edge lalu memasang tema dan AtelierApp sebagai isi layar
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtelierTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AtelierApp()
                }
            }
        }
    }
}
