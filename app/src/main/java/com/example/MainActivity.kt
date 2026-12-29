package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.EpramukaApp
import com.example.ui.EpramukaViewModel
import com.example.ui.theme.EPramukaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: EpramukaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EPramukaTheme {
                EpramukaApp(viewModel = viewModel)
            }
        }
    }
}
