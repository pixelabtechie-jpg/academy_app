package com.academymanager.data.remote

import com.academymanager.data.remote.dto.ApiResponse
import com.academymanager.data.remote.dto.BranchDto
import com.academymanager.data.remote.dto.CourseDto
import com.academymanager.data.remote.dto.CreateCourseDto
import com.academymanager.data.remote.dto.LoginResponseDto
import com.academymanager.data.remote.dto.PagedResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.plugin
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class AcademyApiClient(
    private val tokenStore: TokenStore,
    val baseUrl: String = defaultApiBaseUrl()
) {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    val http = HttpClient {
        install(HttpCookies)
        install(ContentNegotiation) {
            json(this@AcademyApiClient.json)
        }
        install(DefaultRequest) {
            url(baseUrl)
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            val path = url.pathSegments.joinToString("/")
            if (!path.endsWith("auth/login") && !path.endsWith("auth/refresh")) {
                tokenStore.getAccessToken()?.takeIf { it.isNotBlank() }?.let { token ->
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
        }
    }.also { client ->
        client.plugin(HttpSend).intercept { request ->
            val originalCall = execute(request)
            val path = request.url.pathSegments.joinToString("/")
            if ((path.endsWith("auth/login") || path.endsWith("auth/refresh")) && originalCall.response.status.isSuccess()) {
                val cookiePairs = originalCall.response.headers
                    .getAll(HttpHeaders.SetCookie)
                    .orEmpty()
                    .mapNotNull { it.substringBefore(";").trim().takeIf(String::isNotBlank) }
                if (cookiePairs.isNotEmpty()) {
                    tokenStore.saveRefreshCookie(cookiePairs.joinToString("; "))
                }
            }
            if (originalCall.response.status == HttpStatusCode.Unauthorized &&
                !path.endsWith("auth/login") &&
                !path.endsWith("auth/refresh")
            ) {
                val failedToken = request.headers[HttpHeaders.Authorization]?.removePrefix("Bearer ")
                val refreshed = refreshMutex.withLock {
                    val currentToken = tokenStore.getAccessToken()
                    if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                        currentToken
                    } else {
                        runCatching {
                            val savedCookie = tokenStore.getRefreshCookie()
                            val refreshCall = client.post("/api/v1/auth/refresh") {
                                if (!savedCookie.isNullOrBlank()) {
                                    header(HttpHeaders.Cookie, savedCookie)
                                }
                            }
                            if (refreshCall.status.isSuccess()) {
                                val body: ApiResponse<LoginResponseDto> = refreshCall.body()
                                val newToken = body.data?.accessToken?.takeIf { it.isNotBlank() }
                                if (newToken != null) {
                                    tokenStore.saveSession(
                                        accessToken = newToken,
                                        userId = body.data.user.id.ifBlank { tokenStore.getUserId().orEmpty() },
                                        role = (body.data.user.primaryRole ?: body.data.user.role).orEmpty()
                                            .ifBlank { tokenStore.getRole().orEmpty() },
                                        academyId = body.data.user.academyId.orEmpty()
                                            .ifBlank { tokenStore.getAcademyId().orEmpty() }
                                    )
                                    newToken
                                } else null
                            } else {
                                if (refreshCall.status == HttpStatusCode.Unauthorized) {
                                    tokenStore.clear()
                                    clearCaches()
                                }
                                null
                            }
                        }.getOrNull()
                    }
                }

                if (refreshed != null) {
                    request.headers.remove(HttpHeaders.Authorization)
                    request.headers.append(HttpHeaders.Authorization, "Bearer $refreshed")
                    execute(request)
                } else {
                    originalCall
                }
            } else {
                originalCall
            }
        }
    }

    private val refreshMutex = Mutex()
    private var cachedSubAcademyId: String? = null
    private var cachedCourseId: String? = null

    fun clearCaches() {
        cachedSubAcademyId = null
        cachedCourseId = null
    }

    suspend fun requireSuccess(response: HttpResponse): HttpResponse {
        if (response.status.isSuccess()) return response
        val raw = runCatching { response.bodyAsText() }.getOrDefault("")
        val msg = runCatching {
            val obj = json.parseToJsonElement(raw) as? JsonObject
            // "Validation failed" alone doesn't tell the user what to fix; the field messages do.
            val fields = (obj?.get("fieldErrors") as? JsonObject)?.values
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                ?.filter { it.isNotBlank() }
                ?.distinct()
                ?.joinToString("\n")
            fields?.takeIf { it.isNotBlank() } ?: (obj?.get("message") as? JsonPrimitive)?.contentOrNull
        }.getOrNull()
        error(msg?.takeIf { it.isNotBlank() } ?: "Request failed (${response.status.value})")
    }

    suspend fun resolveDefaultSubAcademyId(): String {
        cachedSubAcademyId?.takeIf { it.isNotBlank() }?.let { return it }
        val resp: ApiResponse<List<BranchDto>> = requireSuccess(http.get("/api/v1/sub-academies")).body()
        // The list is sorted by name and includes closed branches, so never default to one of those.
        val id = resp.data.orEmpty()
            .firstOrNull { it.status == null || it.status.equals("ACTIVE", ignoreCase = true) }
            ?.id?.takeIf { it.isNotBlank() }
            ?: error("No active branch found for this academy")
        cachedSubAcademyId = id
        return id
    }

    suspend fun resolveDefaultCourseId(): String {
        cachedCourseId?.takeIf { it.isNotBlank() }?.let { return it }
        val resp: ApiResponse<PagedResponse<CourseDto>> = http.get("/api/v1/courses") {
            parameter("size", 20)
        }.body()
        val existing = resp.data?.items?.firstOrNull()?.id?.takeIf { it.isNotBlank() }
        if (existing != null) {
            cachedCourseId = existing
            return existing
        }
        val created: ApiResponse<CourseDto> = requireSuccess(
            http.post("/api/v1/courses") {
                setBody(CreateCourseDto(name = "General Training", code = "GEN"))
            }
        ).body()
        val id = created.data?.id?.takeIf { it.isNotBlank() }
            ?: error(created.message ?: "Failed to resolve course")
        cachedCourseId = id
        return id
    }
}
