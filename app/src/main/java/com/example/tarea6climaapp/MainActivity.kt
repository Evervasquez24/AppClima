package com.example.tarea6climaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherResponse(val main: Main, val weather: List<Weather>, val name: String)
data class Main(val temp: Double)
data class Weather(val description: String, val icon: String)

interface WeatherApi {
    @GET("weather")
    suspend fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "es"
    ): WeatherResponse
}

class WeatherViewModel : ViewModel() {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/data/2.5/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    var result by mutableStateOf<WeatherResponse?>(null)
    var error by mutableStateOf("")

    suspend fun buscarClima(ciudad: String) {
        try {

            result = api.getWeather(ciudad, "420bd9acf3ad56bf04ad66ecb9975a02")
            error = ""
        } catch (e: Exception) {
            error = "No se encontró la ciudad"
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            val viewModel: WeatherViewModel = viewModel()
            var ciudadInput by remember { mutableStateOf("") }

            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = "https://png.pngtree.com/thumb_back/fh260/20161118/pngtree-Sky-Atmosphere-Weather-Cloudscape-photo-34002.jpg",
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop // Esto hace que la foto llene toda la pantalla
                )


                Surface(
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxSize()
                ) {}

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .systemBarsPadding(), // Evita que el buscador choque con la barra de notificaciones
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Clima App",
                        style = MaterialTheme.typography.headlineMedium,
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = ciudadInput,
                        onValueChange = { ciudadInput = it },
                        label = {
                            Text(
                                "¿Qué ciudad buscas?",
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = androidx.compose.ui.graphics.Color.White,
                            unfocusedTextColor = androidx.compose.ui.graphics.Color.White,
                            focusedBorderColor = androidx.compose.ui.graphics.Color.White,
                            unfocusedBorderColor = androidx.compose.ui.graphics.Color.LightGray
                        )
                    )

                    Button(
                        onClick = { scope.launch { viewModel.buscarClima(ciudadInput) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(
                            "Buscar",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    if (viewModel.error.isNotEmpty()) {
                        Text(viewModel.error, color = androidx.compose.ui.graphics.Color.Yellow)
                    }

                    viewModel.result?.let { info ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(info.name, style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "${info.main.temp.toInt()}°C",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                                Text(
                                    info.weather[0].description.uppercase(),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                AsyncImage(
                                    model = "https://openweathermap.org/img/wn/${info.weather[0].icon}@4x.png", // @4x para mejor calidad
                                    contentDescription = null,
                                    modifier = Modifier.size(120.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}