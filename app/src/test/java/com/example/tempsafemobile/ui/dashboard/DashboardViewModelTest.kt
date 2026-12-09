package com.example.tempsafemobile.ui.dashboard

import com.example.tempsafemobile.data.remote.AccountResponse
import com.example.tempsafemobile.data.remote.ReadingResponse
import com.example.tempsafemobile.data.remote.SignInRequest
import com.example.tempsafemobile.data.remote.TempSafeService
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private val service = FakeService()
    private val viewModel = DashboardViewModel(service)

    @Test
    fun loadsImmediatelyThenAutomaticallyAndStopsWhenCancelled() = runTest {
        val job = backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        assertEquals("sample-1", viewModel.state.reading?.id)
        assertEquals(1, service.calls)
        service.response = service.response!!.copy(sampleId = "sample-2", temperatureC = 23.1)
        advanceTimeBy(14_999)
        runCurrent()
        assertEquals(1, service.calls)
        advanceTimeBy(1)
        runCurrent()
        assertEquals("sample-2", viewModel.state.reading?.id)
        assertEquals(2, service.calls)
        job.cancelAndJoin()
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(2, service.calls)
        assertFalse(viewModel.state.loading)
    }

    @Test
    fun connectionFailureKeepsTheLastMeasurementAndRecoversAutomatically() = runTest {
        backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        val original = viewModel.state.reading
        service.failure = IOException("Offline test")
        advanceTimeBy(15_000)
        runCurrent()
        assertEquals(original, viewModel.state.reading)
        assertEquals(ReadingProblem.CONNECTION, viewModel.state.problem)
        assertFalse(viewModel.state.loading)
        service.failure = null
        service.response = service.response!!.copy(sampleId = "sample-2")
        advanceTimeBy(15_000)
        runCurrent()
        assertEquals("sample-2", viewModel.state.reading?.id)
        assertNull(viewModel.state.problem)
    }

    @Test
    fun missingReadingClearsTheOldValueAndContinuesChecking() = runTest {
        backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        service.failure = httpError(404)
        advanceTimeBy(15_000)
        runCurrent()
        assertNull(viewModel.state.reading)
        assertEquals(ReadingProblem.NO_READINGS, viewModel.state.problem)
        service.failure = null
        advanceTimeBy(15_000)
        runCurrent()
        assertEquals("sample-1", viewModel.state.reading?.id)
    }

    @Test
    fun expiredSessionClearsTheReadingAndStopsRequests() = runTest {
        var expired = 0
        backgroundScope.launch { viewModel.observeLatestReading("TS-01") { expired++ } }
        runCurrent()
        service.failure = httpError(401)
        advanceTimeBy(15_000)
        runCurrent()
        assertNull(viewModel.state.reading)
        assertEquals(1, expired)
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(2, service.calls)
    }

    @Test
    fun serverAndInvalidResponsesKeepTheOriginalMeasurement() = runTest {
        backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        val original = viewModel.state.reading
        service.failure = httpError(503)
        advanceTimeBy(15_000)
        runCurrent()
        assertEquals(ReadingProblem.SERVER, viewModel.state.problem)
        assertEquals(original, viewModel.state.reading)
        service.failure = null
        service.response = null
        advanceTimeBy(15_000)
        runCurrent()
        assertEquals(ReadingProblem.INVALID_RESPONSE, viewModel.state.problem)
        assertEquals(original, viewModel.state.reading)
    }

    @Test
    fun slowRequestsDoNotOverlapAndCancellationDiscardsTheirResult() = runTest {
        service.gate = CompletableDeferred()
        val job = backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        assertTrue(viewModel.state.loading)
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(1, service.calls)
        job.cancelAndJoin()
        service.gate!!.complete(Unit)
        runCurrent()
        assertNull(viewModel.state.reading)
        assertFalse(viewModel.state.loading)
    }

    @Test
    fun changingContainerDoesNotShowThePreviousContainersReading() = runTest {
        val first = backgroundScope.launch { viewModel.observeLatestReading("TS-01") {} }
        runCurrent()
        first.cancelAndJoin()
        service.failure = IOException("Offline test")
        backgroundScope.launch { viewModel.observeLatestReading("TS-02") {} }
        runCurrent()
        assertNull(viewModel.state.reading)
        assertEquals(ReadingProblem.CONNECTION, viewModel.state.problem)
    }

    private fun httpError(code: Int) =
        HttpException(Response.error<Unit>(code, "{}".toResponseBody()))

    private class FakeService : TempSafeService {
        override suspend fun history(
            boxId: String,
            start: String,
            end: String,
            before: Long?,
            limit: Int
        ): List<ReadingResponse> = error("Unused in this test")

        var calls = 0
        var gate: CompletableDeferred<Unit>? = null
        var failure: Exception? = null
        var response: ReadingResponse? = ReadingResponse(
            sampleId = "sample-1", boxId = "TS-01", temperatureC = 22.4,
            observedAt = "2026-12-06T10:20:30Z", clockReliable = true,
            quality = "valid", freshness = "stale"
        )

        override suspend fun latestReading(boxId: String): ReadingResponse? {
            calls++
            gate?.await()
            failure?.let { throw it }
            return response
        }

        override suspend fun signIn(credentials: SignInRequest) = error("Not used by the dashboard")
        override suspend fun account(): AccountResponse = error("Not used by the dashboard")
        override suspend fun signOut() = error("Not used by the dashboard")
    }
}
