package app.orbis.data.network

import app.orbis.domain.model.AppError
import okhttp3.OkHttpClient
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object ErrorMapper {
    fun redactSecrets(text: String, secret: String?): String {
        var cleaned = text
        if (!secret.isNullOrBlank()) {
            cleaned = cleaned.replace(secret, "[REDACTED]")
        }
        cleaned = cleaned.replace(Regex("""Bearer\s+[A-Za-z0-9\-_.]+"""), "Bearer [REDACTED]")
        return cleaned
    }

    fun fromHttp(code: Int, body: String, secret: String?): AppError {
        val safeBody = redactSecrets(body.take(800), secret)
        return when (code) {
            401 -> AppError(
                "Invalid API key (401).",
                "Check that your API key is copied completely and has not expired.",
                "HTTP $code: $safeBody"
            )
            403 -> AppError(
                "Access denied (403).",
                "Your key may not have permission for this model or endpoint.",
                "HTTP $code: $safeBody"
            )
            404 -> AppError(
                "Endpoint or model not found (404).",
                "Verify the Base URL, API format, and model ID.",
                "HTTP $code: $safeBody"
            )
            429 -> AppError(
                "Rate limit or quota reached (429).",
                "Wait a moment or check your provider credit/quota balance.",
                "HTTP $code: $safeBody"
            )
            in 500..599 -> AppError(
                "Provider server error ($code).",
                "This is an issue on the provider's side. Try again shortly.",
                "HTTP $code: $safeBody"
            )
            else -> AppError(
                "Request failed (HTTP $code).",
                "Review the technical details below.",
                "HTTP $code: $safeBody"
            )
        }
    }

    fun fromException(e: Throwable, secret: String?): AppError {
        val detail = redactSecrets("${e::class.simpleName}: ${e.message}", secret)
        return when (e) {
            is UnknownHostException -> AppError(
                "No internet connection or unknown host.",
                "Check your connection and Base URL spelling.",
                detail
            )
            is SocketTimeoutException -> AppError(
                "Request timed out.",
                "The provider took too long to respond. Try again.",
                detail
            )
            is IOException -> AppError(
                "Network connection interrupted.",
                "Your prompt has been kept. Retry when back online.",
                detail
            )
            else -> AppError(
                "Unexpected error occurred.",
                "Review the technical details below.",
                detail
            )
        }
    }
}

object HttpClients {
    /**
     * Never follows cross-host redirects with auth headers attached.
     * Each adapter explicitly attaches credentials only to the profile's host.
     */
    fun create(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    /** Client used for external media downloads with zero auth headers. */
    fun createMediaClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
}
