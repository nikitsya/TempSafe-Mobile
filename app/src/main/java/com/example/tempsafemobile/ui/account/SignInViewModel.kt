package com.example.tempsafemobile.ui.account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tempsafemobile.data.remote.AccountResponse
import com.example.tempsafemobile.data.remote.SignInRequest
import com.example.tempsafemobile.data.remote.TempSafeClient
import com.example.tempsafemobile.data.remote.TempSafeService
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class SignedInAccount(val username: String, val boxIds: List<String>)

enum class SignInError { CREDENTIALS, CONNECTION, SERVER, SESSION, INVALID_RESPONSE, SIGN_OUT }

data class SignInState(
    val account: SignedInAccount? = null,
    val busy: Boolean = false,
    val error: SignInError? = null
)

class SignInViewModel(
    private val service: TempSafeService = TempSafeClient.service,
    private val clearSession: () -> Unit = TempSafeClient::clearSession
) : ViewModel() {
    var state by mutableStateOf(SignInState())
        private set

    fun signIn(username: String, password: String) {
        if (state.busy || state.account != null || username.isBlank() || password.isEmpty()) return
        state = SignInState(busy = true)
        viewModelScope.launch {
            var credentialsAccepted = false
            try {
                service.signIn(SignInRequest(username.trim(), password))
                credentialsAccepted = true
                // Verify the session before showing a successful sign-in.
                state = SignInState(account = validateAccount(service.account()))
            } catch (error: CancellationException) {
                throw error
            } catch (error: HttpException) {
                state = SignInState(
                    error = when {
                        error.code() == 401 && !credentialsAccepted -> SignInError.CREDENTIALS
                        error.code() == 401 -> SignInError.SESSION
                        else -> SignInError.SERVER
                    }
                )
            } catch (error: IOException) {
                state = SignInState(error = SignInError.CONNECTION)
            } catch (error: JsonParseException) {
                state = SignInState(error = SignInError.INVALID_RESPONSE)
            } catch (error: InvalidAccountResponse) {
                state = SignInState(error = SignInError.INVALID_RESPONSE)
            } finally {
                if (state.account == null) clearSession()
                state = state.copy(busy = false)
            }
        }
    }

    fun sessionExpired() {
        clearSession()
        state = SignInState(error = SignInError.SESSION)
    }

    fun signOut() {
        if (state.busy || state.account == null) return
        state = state.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                service.signOut()
                state = SignInState()
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                state = SignInState(error = SignInError.SIGN_OUT)
            } catch (error: HttpException) {
                state = SignInState(error = SignInError.SIGN_OUT)
            } finally {
                // Local sign-out still works when the server cannot be reached.
                clearSession()
                state = state.copy(account = null, busy = false)
            }
        }
    }

    private fun validateAccount(response: AccountResponse?): SignedInAccount {
        val username =
            response?.username?.takeIf { it.isNotBlank() } ?: throw InvalidAccountResponse()
        val boxes = response.boxIds?.map { box ->
            box?.takeIf { it.isNotBlank() } ?: throw InvalidAccountResponse()
        } ?: throw InvalidAccountResponse()
        return SignedInAccount(username, boxes.distinct())
    }

    private class InvalidAccountResponse : Exception()
}
