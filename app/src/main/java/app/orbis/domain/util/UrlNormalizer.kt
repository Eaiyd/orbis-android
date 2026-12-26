package app.orbis.domain.util

import java.net.URI

object UrlNormalizer {

    sealed interface Result {
        data class Valid(val baseUrl: String, val host: String) : Result
        data class Invalid(val reason: String) : Result
    }

    /**
     * Requires HTTPS, trims whitespace and trailing slashes, and strips a trailing
     * /v1 or /v1beta segment so adapters never produce /v1/v1/... paths.
     */
    fun normalize(raw: String): Result {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return Result.Invalid("Base URL cannot be empty.")
        val uri = try {
            URI(trimmed)
        } catch (e: Exception) {
            return Result.Invalid("Base URL is not a valid URI.")
        }
        val scheme = uri.scheme?.lowercase()
        if (scheme != "https") {
            return Result.Invalid("HTTPS is required for Base URLs to protect your API key.")
        }
        val host = uri.host
        if (host.isNullOrBlank()) {
            return Result.Invalid("Base URL must include a valid host name.")
        }
        var path = (uri.rawPath ?: "").trimEnd('/')
        if (path.endsWith("/v1beta", ignoreCase = true)) {
            path = path.dropLast("/v1beta".length).trimEnd('/')
        } else if (path.endsWith("/v1", ignoreCase = true)) {
            path = path.dropLast("/v1".length).trimEnd('/')
        }
        val portPart = if (uri.port != -1 && uri.port != 443) ":${uri.port}" else ""
        return Result.Valid(baseUrl = "https://$host$portPart$path", host = host.lowercase())
    }

    fun joinPath(normalizedBaseUrl: String, path: String): String {
        val cleanBase = normalizedBaseUrl.trimEnd('/')
        val cleanPath = path.trimStart('/')
        return "$cleanBase/$cleanPath"
    }
}
