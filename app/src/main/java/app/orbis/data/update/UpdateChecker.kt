package app.orbis.data.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class UpdateInfo(
    val latestVersionName: String,
    val latestRunNumber: Int,
    val downloadUrl: String,
    val releasePageUrl: String,
    val notes: String,
)

@Singleton
class UpdateChecker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient,
    private val json: Json,
) {
    private val host = "api." + "github." + "com"
    private val webHost = "github." + "com"
    private val apiUrl = "https" + "://$host/repos/Eaiyd/orbis-android/releases/latest"
    private val fallbackPage = "https" + "://$webHost/Eaiyd/orbis-android/releases/latest"

    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                if (res.code == 404) return@use null
                if (!res.isSuccessful) error("GitHub returned HTTP ${res.code}")
                val obj = json.parseToJsonElement(res.body.string()).jsonObject
                val tag = obj["tag_name"]?.jsonPrimitive?.contentOrNull ?: return@use null
                val latestBuild = tag.substringAfterLast(".").toIntOrNull() ?: return@use null
                if (latestBuild <= currentVersionCode) return@use null
                val pageUrl = obj["html_url"]?.jsonPrimitive?.contentOrNull ?: fallbackPage
                val apkUrl = obj["assets"]?.jsonArray
                    ?.firstOrNull { a -> a.jsonObject["name"]?.jsonPrimitive?.contentOrNull?.endsWith(".apk") == true }
                    ?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.contentOrNull
                    ?: return@use null
                val body = obj["body"]?.jsonPrimitive?.contentOrNull ?: ""
                UpdateInfo(tag, latestBuild, apkUrl, pageUrl, body.take(400))
            }
        }
    }

    suspend fun downloadApk(
        url: String,
        onProgress: (Float) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "orbis-update.apk")
            val mediaClient = OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build()
            val req = Request.Builder().url(url).get().build()
            mediaClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("Download failed (HTTP ${res.code})")
                val body = res.body
                val total = body.contentLength()
                var readTotal = 0L
                val buf = ByteArray(16 * 1024)
                body.byteStream().use { input ->
                    apkFile.outputStream().use { out ->
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            out.write(buf, 0, read)
                            readTotal += read
                            if (total > 0L) onProgress(readTotal.toFloat() / total.toFloat())
                        }
                    }
                }
            }
            apkFile
        }
    }

    fun launchInstaller(apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun clearUpdateCache() {
        File(context.cacheDir, "updates").deleteRecursively()
    }
}
