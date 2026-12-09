package com.example.tempsafemobile.ui.account

import com.example.tempsafemobile.data.remote.AccountResponse
import com.example.tempsafemobile.data.remote.ReadingResponse
import com.example.tempsafemobile.data.remote.SignInRequest
import com.example.tempsafemobile.data.remote.TempSafeService
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {
    private val service = FakeService()
    private var clearedSessions = 0
    private val viewModel by lazy { SignInViewModel(service) { clearedSessions++ } }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun signInVerifiesTheAccountAndPreservesPasswordWhitespace() = runTest {
        viewModel.signIn(" student ", " test password ")
        assertTrue(viewModel.state.busy)
        advanceUntilIdle()
        assertEquals(listOf("signIn", "account"), service.calls)
        assertEquals("student", service.credentials?.username)
        assertEquals(" test password ", service.credentials?.password)
        assertEquals(SignedInAccount("student", listOf("TS-01")), viewModel.state.account)
        assertFalse(viewModel.state.busy)
        assertEquals(0, clearedSessions)
    }

    @Test
    fun blankFieldsDoNotMakeRequests() = runTest {
        viewModel.signIn(" ", "password")
        viewModel.signIn("student", "")
        advanceUntilIdle()
        assertTrue(service.calls.isEmpty())
        assertFalse(viewModel.state.busy)
    }

    @Test
    fun repeatedTapsDoNotSubmitTwice() = runTest {
        service.signInGate = CompletableDeferred()
        viewModel.signIn("student", "password")
        viewModel.signIn("student", "password")
        runCurrent()
        assertEquals(listOf("signIn"), service.calls)
        assertTrue(viewModel.state.busy)
        service.signInGate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf("signIn", "account"), service.calls)
    }

    @Test
    fun rejectedCredentialsLeaveTheUserSignedOut() = runTest {
        service.signInFailure = httpError(401)
        viewModel.signIn("student", "incorrect")
        advanceUntilIdle()
        assertEquals(SignInError.CREDENTIALS, viewModel.state.error)
        assertEquals(listOf("signIn"), service.calls)
        assertNull(viewModel.state.account)
        assertEquals(1, clearedSessions)
    }

    @Test
    fun unconfirmedSessionDoesNotShowSuccess() = runTest {
        service.accountFailure = httpError(401)
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        assertEquals(SignInError.SESSION, viewModel.state.error)
        assertNull(viewModel.state.account)
        assertEquals(1, clearedSessions)
    }

    @Test
    fun connectionFailureCanBeRetried() = runTest {
        service.signInFailure = IOException("Offline test")
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        assertEquals(SignInError.CONNECTION, viewModel.state.error)
        assertFalse(viewModel.state.busy)
        service.signInFailure = null
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        assertNull(viewModel.state.error)
        assertEquals("student", viewModel.state.account?.username)
    }

    @Test
    fun serverErrorIsDistinctFromIncorrectCredentials() = runTest {
        service.signInFailure = httpError(503)
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        assertEquals(SignInError.SERVER, viewModel.state.error)
    }

    @Test
    fun malformedAccountResponsesAreRejected() = runTest {
        listOf(
            null,
            AccountResponse(username = "student"),
            AccountResponse(username = "", boxIds = emptyList()),
            AccountResponse(username = "student", boxIds = listOf(null))
        ).forEach { response ->
            service.response = response
            viewModel.signIn("student", "password")
            advanceUntilIdle()
            assertEquals(SignInError.INVALID_RESPONSE, viewModel.state.error)
            assertNull(viewModel.state.account)
        }
    }

    @Test
    fun accountWithoutContainersCanStillSignIn() = runTest {
        service.response = AccountResponse("student", emptyList())
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        assertEquals(emptyList<String>(), viewModel.state.account?.boxIds)
        assertNull(viewModel.state.error)
    }

    @Test
    fun expiredSessionClearsTheAccountAndRequestsSignInAgain() = runTest {
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        viewModel.sessionExpired()
        assertNull(viewModel.state.account)
        assertEquals(SignInError.SESSION, viewModel.state.error)
        assertEquals(1, clearedSessions)
    }

    @Test
    fun signOutRevokesTheSessionAndClearsLocalState() = runTest {
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        viewModel.signOut()
        advanceUntilIdle()
        assertEquals(listOf("signIn", "account", "signOut"), service.calls)
        assertEquals(SignInState(), viewModel.state)
        assertEquals(1, clearedSessions)
    }

    @Test
    fun offlineSignOutStillClearsTheLocalSession() = runTest {
        viewModel.signIn("student", "password")
        advanceUntilIdle()
        service.signOutFailure = IOException("Offline test")
        viewModel.signOut()
        advanceUntilIdle()
        assertNull(viewModel.state.account)
        assertFalse(viewModel.state.busy)
        assertEquals(SignInError.SIGN_OUT, viewModel.state.error)
        assertEquals(1, clearedSessions)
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

        val calls = mutableListOf<String>()
        var credentials: SignInRequest? = null
        var response: AccountResponse? = AccountResponse("student", listOf("TS-01"))
        var signInFailure: Exception? = null
        var accountFailure: Exception? = null
        var signOutFailure: Exception? = null
        var signInGate: CompletableDeferred<Unit>? = null

        override suspend fun signIn(credentials: SignInRequest) {
            calls += "signIn"
            this.credentials = credentials
            signInGate?.await()
            signInFailure?.let { throw it }
        }

        override suspend fun account(): AccountResponse? {
            calls += "account"
            accountFailure?.let { throw it }
            return response
        }

        override suspend fun signOut() {
            calls += "signOut"
            signOutFailure?.let { throw it }
        }

        override suspend fun latestReading(boxId: String): ReadingResponse =
            error("Not used during sign-in")
    }
}
