package com.ganz.launcher.feature.weather

import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class WeatherState(
    val temperature: String = "26°C",
    val condition: String = "Cerah Berawan",
    val location: String = "Mencari Lokasi...",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherService {

    var state by mutableStateOf(WeatherState())
        private set

    suspend fun updateLocationAndWeather(context: Context) {
        state = state.copy(isLoading = true, error = null)

        withContext(Dispatchers.IO) {
            val location = detectLocation(context)
            val city = if (location != null) detectCityFromLocation(context, location) ?: "Indonesia" else "Indonesia"

            val (temp, cond) = if (location != null) {
                fetchRealWeatherFromApi(location.latitude, location.longitude) ?: calculateFallbackWeather()
            } else {
                calculateFallbackWeather()
            }

            withContext(Dispatchers.Main) {
                state = WeatherState(
                    temperature = temp,
                    condition = cond,
                    location = city,
                    isLoading = false
                )
            }
        }
    }

    private fun detectLocation(context: Context): Location? {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

            val hasCoarse = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val hasFine = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!hasCoarse && !hasFine) return null

            var location: Location? = null
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                location = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            }
            if (location == null && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                location = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
            location
        } catch (e: Exception) {
            Log.e("WeatherService", "Error detecting location", e)
            null
        }
    }

    private fun detectCityFromLocation(context: Context, location: Location): String? {
        return try {
            if (!Geocoder.isPresent()) return null
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var cityName: String? = null
                try {
                    geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val addr = addresses[0]
                            cityName = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                        }
                    }
                } catch (e: Exception) {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        cityName = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                    }
                }
                cityName
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    addr.locality ?: addr.subAdminArea ?: addr.adminArea
                } else null
            }
        } catch (e: Exception) {
            Log.e("WeatherService", "Error geocoding city", e)
            null
        }
    }

    private fun fetchRealWeatherFromApi(lat: Double, lon: Double): Pair<String, String>? {
        return try {
            val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                val json = JSONObject(response.toString())
                val current = json.getJSONObject("current")
                val tempDouble = current.getDouble("temperature_2m")
                val weatherCode = current.getInt("weather_code")

                val tempStr = "${tempDouble.roundToInt()}°C"
                val conditionStr = mapWeatherCodeToCondition(weatherCode)
                Pair(tempStr, conditionStr)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("WeatherService", "Error fetching real weather from Open-Meteo", e)
            null
        }
    }

    private fun mapWeatherCodeToCondition(code: Int): String {
        return when (code) {
            0 -> "Cerah"
            1, 2 -> "Cerah Berawan"
            3 -> "Berawan"
            45, 48 -> "Berkabut"
            51, 53, 55, 56, 57 -> "Gerimis"
            61, 63, 65, 66, 67 -> "Hujan"
            71, 73, 75, 77 -> "Salju"
            80, 81, 82 -> "Hujan Lebat"
            85, 86 -> "Hujan Salju"
            95, 96, 99 -> "Hujan Petir"
            else -> "Cerah Berawan"
        }
    }

    private fun calculateFallbackWeather(): Pair<String, String> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..11 -> Pair("27°C", "Cerah Berawan")
            in 12..16 -> Pair("30°C", "Cerah")
            in 17..18 -> Pair("26°C", "Berawan")
            else -> Pair("24°C", "Cerah Berawan")
        }
    }
}
