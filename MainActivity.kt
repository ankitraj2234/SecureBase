package com.securebase

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.securebase.presentation.navigation.SecureBaseNavigation
import com.securebase.presentation.theme.SecureBaseTheme
import com.securebase.utils.security.DataLossPreventionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable DLP (Data Loss Prevention)
        DataLossPreventionManager.enableScreenProtection(this)

        // Enable edge-to-edge display
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            SecureBaseTheme {
                val systemUiController = rememberSystemUiController()

                // Set system UI colors
                systemUiController.setSystemBarsColor(
                    color = MaterialTheme.colorScheme.background,
                    darkIcons = false
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SecureBaseNavigation()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Check for screen recording
        if (DataLossPreventionManager.detectScreenRecording()) {
            // Handle screen recording detection
            finish()
        }
    }
}
