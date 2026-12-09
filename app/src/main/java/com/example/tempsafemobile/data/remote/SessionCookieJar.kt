package com.example.tempsafemobile.data.remote

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/** Keep the TempSafe session in memory and send it only to its HTTPS host. */
class SessionCookieJar(private val host: String) : CookieJar {
    private var session: Cookie? = null

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (!url.isHttps || url.host != host) return
        cookies.lastOrNull {
            it.name == "__Host-tempsafe_session" && it.secure && it.hostOnly &&
                    it.domain == host && it.path == "/"
        }?.let { session = it.takeIf { cookie -> cookie.expiresAt > System.currentTimeMillis() } }
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookie = session ?: return emptyList()
        if (cookie.expiresAt <= System.currentTimeMillis()) {
            session = null
            return emptyList()
        }
        return if (url.isHttps && url.host == host && cookie.matches(url)) listOf(cookie) else emptyList()
    }

    @Synchronized
    fun clear() {
        session = null
    }
}
