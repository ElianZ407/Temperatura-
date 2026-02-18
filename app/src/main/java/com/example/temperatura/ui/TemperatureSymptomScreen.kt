package com.example.temperatura.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.temperatura.viewmodel.TemperatureViewModel

@Composable
fun TemperatureSymptomScreen(viewModel: TemperatureViewModel = viewModel()) {
    val symptom = viewModel.symptom.value
    val errorMessage = viewModel.errorMessage.value
    val records = viewModel.records
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.fetchTemperature()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = "Temperatura", style = TextStyle(fontSize = 36.sp))
        Spacer(modifier = Modifier.height(32.dp))
        val temperature = viewModel.temperature.value
        if (temperature != null) {
            Text(
                text = "$temperature °C",
                style = TextStyle(fontSize = 64.sp)
            )
        } else {
            Text(text = "Cargando...", style = TextStyle(fontSize = 64.sp))
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = it,
                color = Color.Red,
                style = TextStyle(fontSize = 14.sp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "¿Cómo te sientes?", style = TextStyle(fontSize = 24.sp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = symptom,
            onValueChange = { viewModel.onSymptomChange(it) },
            label = { Text("Síntoma") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                viewModel.saveRecord()
                Toast.makeText(context, "Registro guardado", Toast.LENGTH_SHORT).show()
            },
            enabled = symptom.isNotBlank(),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(text = "Guardar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(records) { record ->
                Text(record)
            }
        }
    }
}