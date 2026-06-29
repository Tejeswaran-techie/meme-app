package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MeeMeeDashboardScreen
import com.example.ui.screens.MeeMeeLoginScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MemeViewModel = viewModel()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Crossfade(targetState = isLoggedIn, label = "screenTransition") { loggedIn ->
                        if (loggedIn) {
                            MeeMeeDashboardScreen(viewModel = viewModel)
                        } else {
                            MeeMeeLoginScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
