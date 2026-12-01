package app.wakil.agent.data.integrations

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JobRadarRepository {
    sealed interface Result {
        data class Success(val offers: List<JobRadarOffer>) : Result
        data class Error(val message: String) : Result
    }

    suspend fun load(timeoutMs: Int = 20_000): Result = withContext(Dispatchers.IO) {
        val connection = URL(JobRadarContract.OFFERS_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) {
                return@withContext Result.Error("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val offers = JobRadarContract.parse(body)
            if (offers.isEmpty()) Result.Error("No valid offers") else Result.Success(offers)
        } catch (error: Exception) {
            Result.Error(error.message ?: "Network error")
        } finally {
            connection.disconnect()
        }
    }
}
