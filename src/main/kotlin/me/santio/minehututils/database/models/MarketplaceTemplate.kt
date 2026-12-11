package me.santio.minehututils.database.models

import gg.ingot.iron.annotations.Model
import gg.ingot.iron.bindings.Bindings
import gg.ingot.iron.strategies.NamingStrategy

@Model(table = "marketplace_templates", naming = NamingStrategy.SNAKE_CASE)
data class MarketplaceTemplate(
    val guildId: String,
    val userId: String,
    val type: String,
    val title: String,
    val content: String,
    val updatedAt: Long
): Bindings
