package com.example.temperatura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.temperatura.ui.TemperatureSymptomScreen
import com.example.temperatura.viewmodel.TemperatureViewModel
import com.example.temperatura.viewmodel.TemperatureViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val viewModelFactory = TemperatureViewModelFactory(application)
        val viewModel = ViewModelProvider(this, viewModelFactory).get(TemperatureViewModel::class.java)
        
        setContent {
            TemperatureSymptomScreen(viewModel = viewModel)
        }
    }
}