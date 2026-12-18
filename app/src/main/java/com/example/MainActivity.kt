package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.configureAppCheck
import com.example.navigation.HunterAppScaffold
import com.example.ui.theme.HunterAiTheme
import com.example.ui.viewmodel.HunterViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: HunterViewModel = viewModel(factory = HunterViewModel.Factory)
            val state by viewModel.state.collectAsStateWithLifecycle()

            HunterAiTheme(
                themeId = state.prefs.themeId,
                darkTheme = state.prefs.isDarkMode
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HunterAppScaffold(viewModel = viewModel)
                }
            }
        }
    }
}
