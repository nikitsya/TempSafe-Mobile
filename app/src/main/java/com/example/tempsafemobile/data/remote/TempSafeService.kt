package com.example.tempsafemobile.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface TempSafeService {
    @POST("api/login")
    suspend fun signIn(@Body credentials: SignInRequest)

    @GET("api/me")
    suspend fun account(): AccountResponse?

    @GET("api/boxes/{boxId}/readings/latest")
    suspend fun latestReading(@Path("boxId") boxId: String): ReadingResponse?

    @GET("api/boxes/{boxId}/readings")
    suspend fun history(
        @Path("boxId") boxId: String,
        @retrofit2.http.Query("start_date") start: String,
        @retrofit2.http.Query("end_date") end: String,
        @retrofit2.http.Query("before_sequence") before: Long?,
        @retrofit2.http.Query("limit") limit: Int = 100
    ): List<ReadingResponse>

    @POST("api/logout")
    suspend fun signOut()
}

class SignInRequest(val username: String, val password: String)

data class AccountResponse(
    val username: String? = null,
    @SerializedName("box_ids") val boxIds: List<String?>? = null
)

// Nullable fields let us validate incomplete responses before displaying them.
data class ReadingResponse(
    @SerializedName("sample_id") val sampleId: String? = null,
    @SerializedName("box_id") val boxId: String? = null,
    @SerializedName("temperature_c") val temperatureC: Double? = null,
    @SerializedName("observed_at") val observedAt: String? = null,
    @SerializedName("clock_reliable") val clockReliable: Boolean? = null,
    val quality: String? = null,
    val freshness: String? = null,
    @SerializedName("temperature_state") val temperatureState: String? = null,
    @SerializedName("sequence_no") val sequence: Long? = null
)
