package com.example.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

object MediaSaver {

    /**
     * Downloads an image via the configured OkHttp client and saves it to Pictures/GfGConnect
     * using MediaStore (zero storage permissions required on Android 10+).
     */
    suspend fun downloadImageToGallery(
        context: Context,
        rawUrl: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val url = HtmlUtils.cleanUrl(rawUrl) ?: error("Invalid image URL")
            val request = Request.Builder().url(url).get().build()
            NetworkClient.imageOkHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Download failed (HTTP ${response.code})")
                }
                val body = response.body ?: error("Empty image response")
                val bytes = body.bytes()
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                val (ext, mime) = when {
                    contentType.contains("png") -> "png" to "image/png"
                    contentType.contains("webp") -> "webp" to "image/webp"
                    contentType.contains("gif") -> "gif" to "image/gif"
                    else -> "jpg" to "image/jpeg"
                }
                val fileName = "gfg_${System.currentTimeMillis()}.$ext"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, mime)
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/GfGConnect",
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Could not create MediaStore entry")
                    resolver.openOutputStream(uri)?.use { out ->
                        out.write(bytes)
                    } ?: error("Could not open output stream")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    "Saved to Pictures/GfGConnect/$fileName"
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "GfGConnect",
                    ).apply { mkdirs() }
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { it.write(bytes) }
                    "Saved to ${file.name}"
                }
            }
        }
    }

    /**
     * Saves a post locally as a readable text file in app storage and returns the file path.
     */
    suspend fun savePostLocallyAsText(
        context: Context,
        postId: Long,
        title: String,
        author: String,
        url: String,
        htmlBody: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "saved_posts").apply { mkdirs() }
            val safeTitle = title.replace(Regex("""[^A-Za-z0-9_-]"""), "_").take(40).ifBlank { "post" }
            val file = File(dir, "${postId}_${safeTitle}.txt")
            val body = HtmlUtils.htmlToPlainText(htmlBody)
            val content = buildString {
                appendLine(title.ifBlank { "GfG Connect Post #$postId" })
                appendLine("Author: $author")
                appendLine("Link: $url")
                appendLine("=".repeat(40))
                appendLine()
                appendLine(body)
            }
            file.writeText(content)
            file
        }
    }
}
