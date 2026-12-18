package com.example.halamantiket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.halamantiket.ui.theme.HalamanTiketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HalamanTiketTheme(darkTheme = false) {
                // halaman tiket dengan state hoisting dan LaunchedEffect
                HalamanTiketScreen()
            }
        }
    }
}
