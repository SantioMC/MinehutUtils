package me.santio.minehututils.helpcenter.models

import com.google.gson.annotations.SerializedName

data class ZendeskArticleSuggestion(
    @SerializedName("stripped_title")
    val title: String
)
