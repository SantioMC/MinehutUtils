package me.santio.minehututils.utils

import net.dv8tion.jda.api.JDA
import kotlin.time.Duration.Companion.minutes

/**
 * Tracks whether the bot is still doing its job, so a stall is noticed instead of the bot looking online.
 */
object Health {

    private val LIMIT = 5.minutes.inWholeNanoseconds

    @Volatile
    private var lastRefresh = System.nanoTime()

    @Volatile
    private var lastConnected = System.nanoTime()

    /**
     * Record that a server list refresh finished. Failed refreshes count too, so the Minehut API being down
     * doesn't make the bot unhealthy.
     */
    fun refreshFinished() {
        lastRefresh = System.nanoTime()
    }

    /**
     * Check whether server list refreshes are still finishing and Discord is connected, allowing for short gaps
     */
    fun isHealthy(bot: JDA): Boolean {
        if (bot.status == JDA.Status.CONNECTED) lastConnected = System.nanoTime()
        val now = System.nanoTime()
        return now - lastRefresh <= LIMIT && now - lastConnected <= LIMIT
    }

}
