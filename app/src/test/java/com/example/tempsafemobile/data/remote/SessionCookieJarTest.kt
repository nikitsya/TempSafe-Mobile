package com.example.tempsafemobile.data.remote

import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionCookieJarTest {
    private val host = "tempsafe.app"
    private val url = "https://tempsafe.app/api/login".toHttpUrl()
    private val jar = SessionCookieJar(host)

    private fun sessionCookie(): Cookie = Cookie.parse(
        url, "__Host-tempsafe_session=test-session; Path=/; Secure; HttpOnly; Max-Age=28800"
    )!!

    @Test
    fun sessionIsAvailableForProtectedRequestsOnTheSameHost() {
        val cookie = sessionCookie()
        jar.saveFromResponse(url, listOf(cookie))
        assertEquals(listOf(cookie), jar.loadForRequest("https://tempsafe.app/api/me".toHttpUrl()))
    }

    @Test
    fun sessionIsNotSentToOtherHostsSubdomainsOrPlainHttp() {
        jar.saveFromResponse(url, listOf(sessionCookie()))
        listOf(
            "https://api.github.com/repos/nikitsya/TempSafe",
            "https://images.tempsafe.app/logo.png",
            "http://tempsafe.app/api/me"
        ).forEach { assertTrue(jar.loadForRequest(it.toHttpUrl()).isEmpty()) }
    }

    @Test
    fun unrelatedResponsesDoNotReplaceTheSession() {
        val cookie = sessionCookie()
        jar.saveFromResponse(url, listOf(cookie))
        val unrelated = Cookie.parse(url, "preferences=dark; Path=/; Secure")!!
        jar.saveFromResponse(url, listOf(unrelated))
        jar.saveFromResponse("https://other.example/".toHttpUrl(), listOf(cookie))
        assertEquals(listOf(cookie), jar.loadForRequest(url))
    }

    @Test
    fun serverSignOutCookieRemovesTheSession() {
        jar.saveFromResponse(url, listOf(sessionCookie()))
        val expired = Cookie.parse(
            url, "__Host-tempsafe_session=; Path=/; Secure; HttpOnly; Max-Age=0"
        )!!
        jar.saveFromResponse(url, listOf(expired))
        assertTrue(jar.loadForRequest(url).isEmpty())
    }

    @Test
    fun clearingSessionRemovesTheCookie() {
        jar.saveFromResponse(url, listOf(sessionCookie()))
        jar.clear()
        assertTrue(jar.loadForRequest(url).isEmpty())
    }
}
