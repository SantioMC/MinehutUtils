package me.santio.minehututils.ext

import io.ktor.client.*
import io.ktor.client.plugins.*
import kotlin.time.Duration.Companion.seconds

/**
 * Limits how long a whole request can take. The CIO engine's own timeouts don't cover the TLS handshake, so
 * without this a connection that freezes during the handshake hangs forever.
 */
fun HttpClientConfig<*>.installTimeout() {
    install(HttpTimeout) {
        requestTimeoutMillis = 15.seconds.inWholeMilliseconds
    }
}
