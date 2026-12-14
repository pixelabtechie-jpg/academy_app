package com.academymanager.data.repository

import com.academymanager.data.remote.AcademyApiClient
import com.academymanager.data.remote.dto.ApiResponse
import com.academymanager.data.remote.dto.PagedResponse
import com.academymanager.domain.model.UserRole
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** The backend caps `size` at 100, so longer lists have to be read page by page. */
internal const val API_PAGE_SIZE = 100

/** Reads every page of a paged list. Throws when any page fails, so callers never see a partial list. */
internal suspend inline fun <reified T> AcademyApiClient.getAllPages(
    path: String,
    crossinline configure: HttpRequestBuilder.() -> Unit = {}
): List<T> {
    val all = mutableListOf<T>()
    var page = 0
    while (true) {
        val resp: ApiResponse<PagedResponse<T>> = requireSuccess(
            http.get(path) {
                parameter("page", page)
                parameter("size", API_PAGE_SIZE)
                configure()
            }
        ).body()
        val data = resp.data ?: break
        all += data.items
        page++
        if (data.items.isEmpty() || page >= data.totalPages) break
    }
    return all
}

/**
 * Maps backend role codes to the app's four experiences. Academy managers use the owner screens;
 * the backend still enforces what they may see and change. Null = a role the app doesn't support.
 */
internal fun parseRoleOrNull(role: String?): UserRole? =
    when (role?.trim()?.uppercase()?.removePrefix("ROLE_")) {
        "OWNER", "ACADEMY_OWNER", "ACADEMIC_ADMIN", "ACADEMY_ADMIN", "ADMIN",
        "ACADEMIC_MANAGER", "ACADEMY_MANAGER", "MANAGER" -> UserRole.OWNER
        "COACH", "HEAD_COACH", "ASSISTANT_COACH" -> UserRole.COACH
        "STUDENT" -> UserRole.STUDENT
        "PARENT" -> UserRole.PARENT
        else -> null
    }

private val isoDatePrefix = Regex("^\\d{4}-\\d{2}-\\d{2}")

/** yyyy-MM-dd (or an ISO instant) -> dd/MM/yyyy for the form. */
internal fun isoToDisplayDate(raw: String?): String {
    val iso = raw?.trim()?.takeIf { isoDatePrefix.containsMatchIn(it) }?.take(10) ?: return raw.orEmpty()
    val (y, m, d) = iso.split("-")
    return "$d/$m/$y"
}
