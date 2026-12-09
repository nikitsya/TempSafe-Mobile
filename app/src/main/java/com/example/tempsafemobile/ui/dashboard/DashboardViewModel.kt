package com.example.tempsafemobile.ui.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.tempsafemobile.data.remote.InvalidReadingResponse
import com.example.tempsafemobile.data.remote.LatestReading
import com.example.tempsafemobile.data.remote.TempSafeClient
import com.example.tempsafemobile.data.remote.TempSafeService
import com.example.tempsafemobile.data.remote.toLatestReading
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import retrofit2.HttpException
import java.io.IOException

enum class ReadingProblem { CONNECTION, SERVER, INVALID_RESPONSE, NO_READINGS }

data class DashboardState(
    val reading: LatestReading? = null,
    val loading: Boolean = false,
    val problem: ReadingProblem? = null
)

class DashboardViewModel(
    private val service: TempSafeService = TempSafeClient.service
) : ViewModel() {
    var state by mutableStateOf(DashboardState())
        private set

    fun clearReading() {
        state = DashboardState()
    }

    suspend fun observeLatestReading(boxId: String, onSessionExpired: () -> Unit) {
        if (state.reading?.boxId != boxId) clearReading()
        try {
            while (currentCoroutineContext().isActive) {
                state = state.copy(loading = true)
                var sessionExpired = false
                val next = try {
                    DashboardState(reading = service.latestReading(boxId).toLatestReading(boxId))
                } catch (error: CancellationException) {
                    throw error
                } catch (error: HttpException) {
                    when (error.code()) {
                        401 -> {
                            sessionExpired = true
                            DashboardState()
                        }

                        403, 404 -> DashboardState(problem = ReadingProblem.NO_READINGS)
                        else -> state.copy(loading = false, problem = ReadingProblem.SERVER)
                    }
                } catch (error: IOException) {
                    state.copy(loading = false, problem = ReadingProblem.CONNECTION)
                } catch (error: JsonParseException) {
                    state.copy(loading = false, problem = ReadingProblem.INVALID_RESPONSE)
                } catch (error: InvalidReadingResponse) {
                    state.copy(loading = false, problem = ReadingProblem.INVALID_RESPONSE)
                }
                currentCoroutineContext().ensureActive()
                state = next
                if (sessionExpired) {
                    onSessionExpired()
                    return
                }
                delay(REFRESH_INTERVAL_MS)
            }
        } finally {
            state = state.copy(loading = false)
        }
    }

    companion object {
        const val REFRESH_INTERVAL_MS = 15_000L
    }
}
