package com.example.temperatura.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.temperatura.network.WeatherApi
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TemperatureViewModel(application: Application) : AndroidViewModel(application) {

    private val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    val temperature = mutableStateOf<Float?>(null)
    val symptom = mutableStateOf("")
    val errorMessage = mutableStateOf<String?>(null)
    val records = mutableStateListOf<String>()

    private val unencryptedPrefs: SharedPreferences
    private val encryptedPrefs: SharedPreferences

    init {
        // 1. Archivo para datos no sensibles (visible en App Inspection)
        unencryptedPrefs = application.getSharedPreferences("unencrypted_records", Context.MODE_PRIVATE)

        // 2. Archivo para el síntoma (encriptado)
        val masterKey = MasterKey.Builder(application)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        encryptedPrefs = EncryptedSharedPreferences.create(
            application,
            "encrypted_symptoms",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        loadRecords()
    }

    private fun loadRecords() {
        records.clear()
        // Leemos las claves del archivo no encriptado
        unencryptedPrefs.all.keys.sorted().forEach { key ->
            val unencryptedPart = unencryptedPrefs.getString(key, "") ?: ""
            // Usamos la misma clave para buscar el síntoma en el archivo encriptado
            val encryptedSymptom = encryptedPrefs.getString(key, "") ?: ""

            // Reconstruimos el registro completo para mostrarlo en la UI
            records.add("$unencryptedPart '$encryptedSymptom'")
        }
        Log.d("MedicalRecord", "Cargados ${records.size} registros reconstruidos.")
    }

    fun onSymptomChange(newSymptom: String) {
        symptom.value = newSymptom
    }

    fun fetchTemperature() {
        viewModelScope.launch {
            errorMessage.value = null
            try {
                val response = api.getTemperature()
                temperature.value = response.main.temp
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                errorMessage.value = "Error de API: ${e.code()} - $errorBody"
                Log.e("TemperatureViewModel", "API Error: ${e.code()}", e)
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
                Log.e("TemperatureViewModel", "Error fetching temperature", e)
            }
        }
    }

    fun saveRecord() {
        val temp = temperature.value
        val sym = symptom.value

        if (temp != null && sym.isNotBlank()) {
            val recordKey = "record_${System.currentTimeMillis()}"
            val unencryptedPart = "Registro: $temp°C, Síntoma:"


            unencryptedPrefs.edit().putString(recordKey, unencryptedPart).apply()


            encryptedPrefs.edit().putString(recordKey, sym).apply()


            records.add("$unencryptedPart '$sym'")

            Log.d("MedicalRecord", "Guardado en 2 archivos (clave: $recordKey)")
            symptom.value = ""
        } else {
            Log.w("MedicalRecord", "No se puede guardar: faltan datos.")
        }
    }
}