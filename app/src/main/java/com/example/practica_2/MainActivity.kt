package com.example.practica_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practica_2.ui.theme.Practica_2Theme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Modelos para la respuesta JSON de la API
data class ExchangeResponse(val conversion_rates: ConversionRates)
data class ConversionRates(val USD: Double)

// Interfaz para la petición HTTP GET
interface ExchangeApiService {
    @GET("v6/cc0f0a4d06979dfe19988a32/latest/MXN")
    suspend fun getExchangeRates(): ExchangeResponse
}

// Configuración de Retrofit para conectar con el servidor
object RetrofitClient {
    private const val BASE_URL = "https://v6.exchangerate-api.com/"
    val apiService: ExchangeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeApiService::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica_2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExchangeRateScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// UI principal que gestiona la lógica y visualización de PIGGO
@Composable
fun ExchangeRateScreen(modifier: Modifier = Modifier) {
    var usdRateValue by remember { mutableStateOf<Double?>(null) }
    var inputAmount by remember { mutableStateOf("") }
    var lastUpdate by remember { mutableStateOf("") }

    // Realiza la petición asíncrona al iniciar la pantalla
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getExchangeRates()
            usdRateValue = response.conversion_rates.USD
            lastUpdate = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        } catch (e: Exception) {
            // Error de conexión
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Título de la aplicación
        Text(
            text = "PIGGO - Finanzas Personales",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Tipo de cambio actual (MXN a USD):", style = MaterialTheme.typography.titleMedium)

        // Texto del tipo de cambio obtenido
        Text(
            text = if (usdRateValue != null) "1 MXN = $usdRateValue USD" else "Cargando...",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )
        
        // Leyenda de fecha y hora
        if (lastUpdate.isNotEmpty()) {
            Text(
                text = "Consultado el: $lastUpdate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        Spacer(modifier = Modifier.height(64.dp))

        // Título de la calculadora
        Text(
            text = "Calculadora de Conversión", 
            style = MaterialTheme.typography.titleLarge, 
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Cuadro de texto para ingresar pesos
        OutlinedTextField(
            value = inputAmount,
            onValueChange = { inputAmount = it },
            label = { Text("Cantidad en Pesos (MXN)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            prefix = { Text("$ ") }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Lógica de cálculo instantáneo
        val convertedValue = usdRateValue?.let { rate ->
            inputAmount.toDoubleOrNull()?.let { amount -> amount * rate }
        }

        if (convertedValue != null) {
            Text(text = "Equivale a:", style = MaterialTheme.typography.bodyMedium)
            // Resultado de la conversión en dólares
            Text(
                text = "${"%.2f".format(convertedValue)} USD",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
