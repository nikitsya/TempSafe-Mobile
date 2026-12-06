package com.example.tempsafemobile.ui.about

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.io.IOException
import retrofit2.HttpException

data class ProjectInfo(val name: String, val description: String?)

interface TempSafeApi {
    @GET("repos/nikitsya/TempSafe")
    suspend fun getProject(): ProjectInfo
}

sealed interface AboutState {
    data object Loading : AboutState
    data class Success(val project: ProjectInfo) : AboutState
    data object Error : AboutState
}

class AboutViewModel : ViewModel() {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TempSafeApi::class.java)

    var state by mutableStateOf<AboutState>(AboutState.Loading)
        private set

    init {
        loadProject()
    }

    fun loadProject() {
        state = AboutState.Loading
        viewModelScope.launch {
            state = try {
                AboutState.Success(api.getProject())
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                AboutState.Error
            } catch (error: HttpException) {
                AboutState.Error
            }
        }
    }
}
