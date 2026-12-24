package me.santio.minehututils.helpcenter

import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.http.*
import me.santio.minehututils.helpcenter.models.ZendeskArticle
import me.santio.minehututils.helpcenter.models.ZendeskArticleSuggestion
import me.santio.minehututils.minehut.Minehut
import java.io.IOException

object Zendesk {

    private const val BASE_URL = "https://support.minehut.com"

    private val httpClient = Minehut.httpClient.config {
        install(HttpTimeout) {
            requestTimeoutMillis = 2000
        }

        HttpResponseValidator {
            validateResponse {
                if (!it.status.isSuccess()) throw IOException("The help center returned ${it.status}")
            }
        }
    }

    suspend fun searchArticles(query: String): List<ZendeskArticle> {
        return httpClient.get("$BASE_URL/api/v2/help_center/articles/search.json") {
            parameter("query", query)
        }.body<SearchResponse<ZendeskArticle>>().results
    }

    suspend fun getArticleSuggestions(query: String): List<ZendeskArticleSuggestion> {
        return httpClient.get("$BASE_URL/hc/api/internal/instant_search.json") {
            parameter("query", query)
        }.body<SearchResponse<ZendeskArticleSuggestion>>().results
    }

    suspend fun getArticle(id: String): ZendeskArticle {
        return httpClient.get("$BASE_URL/api/v2/help_center/articles/$id").body<ArticleResponse>().article
    }

    suspend fun getArticles(results: Int): List<ZendeskArticle> {
        return httpClient.get("$BASE_URL/api/v2/help_center/articles") {
            parameter("per_page", results)
        }.body<ArticlesResponse>().articles
    }

}

private data class SearchResponse<T>(val results: List<T>)

private data class ArticleResponse(val article: ZendeskArticle)

private data class ArticlesResponse(val articles: List<ZendeskArticle>)
