package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.lab5.ui.FlightSearchScreen
import com.example.lab5.ui.FlightSearchViewModel
import com.example.lab5.ui.theme.FlightSearchTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FlightSearchViewModel by viewModels {
        val app = application as FlightSearchApplication
        FlightSearchViewModel.Factory(app.container.repository, app.container.searchPreferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlightSearchTheme {
                FlightSearchScreen(viewModel = viewModel)
            }
        }
    }
}

