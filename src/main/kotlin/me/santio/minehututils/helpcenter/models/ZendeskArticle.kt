package me.santio.minehututils.helpcenter.models

import com.google.gson.annotations.SerializedName

data class ZendeskArticle(
    val id: Long,
    @SerializedName("html_url")
    val htmlUrl: String,
    val title: String,
    val body: String?
)
