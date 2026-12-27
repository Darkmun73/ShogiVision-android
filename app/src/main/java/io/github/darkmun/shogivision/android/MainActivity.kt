package io.github.darkmun.shogivision.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.darkmun.shogivision.android.ui.scanner.BoardScannerScreen
import io.github.darkmun.shogivision.android.ui.theme.ShogiVisionAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShogiVisionAndroidTheme {
                BoardScannerScreen()
            }
        }
    }
}