package com.example.data.remote

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.asResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) GfGConnect-Unofficial/1.2")
                .build()
            chain.proceed(request)
        }
        .build()

    val imageOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
                .header("Accept", "image/avif,image/webp,image/png,image/jpeg,image/*;q=0.8")
                .header("Referer", "https://www.geeksforgeeks.org/")
                .build()
            val response = chain.proceed(request)
            val contentType = response.header("Content-Type").orEmpty().lowercase()
            // CloudFront serves some GfG auth/profile JPEGs & PNGs with application/octet-stream.
            // Use peekBody(16) instead of body.bytes() so large images are never double-buffered in RAM.
            if (response.isSuccessful && (contentType.isBlank() || contentType.contains("octet-stream"))) {
                val body = response.body
                if (body != null) {
                    val sniffedMime = runCatching {
                        val header = response.peekBody(16).bytes()
                        sniffImageMimeType(header)
                    }.getOrNull()
                    if (sniffedMime != null) {
                        val wrapped = body.source().asResponseBody(
                            contentType = sniffedMime.toMediaType(),
                            contentLength = body.contentLength(),
                        )
                        return@addInterceptor response.newBuilder()
                            .header("Content-Type", sniffedMime)
                            .body(wrapped)
                            .build()
                    }
                }
            }
            response
        }
        .build()

    private fun sniffImageMimeType(bytes: ByteArray): String? {
        if (bytes.size < 12) return null
        return when {
            (bytes[0].toInt() and 0xFF) == 0xFF &&
                (bytes[1].toInt() and 0xFF) == 0xD8 &&
                (bytes[2].toInt() and 0xFF) == 0xFF -> "image/jpeg"
            (bytes[0].toInt() and 0xFF) == 0x89 &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte() -> "image/png"
            bytes[0] == 0x47.toByte() &&
                bytes[1] == 0x49.toByte() &&
                bytes[2] == 0x46.toByte() &&
                bytes[3] == 0x38.toByte() -> "image/gif"
            bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() &&
                bytes[2] == 0x46.toByte() && bytes[3] == 0x46.toByte() &&
                bytes[8] == 0x57.toByte() && bytes[9] == 0x45.toByte() &&
                bytes[10] == 0x42.toByte() && bytes[11] == 0x50.toByte() -> "image/webp"
            else -> null
        }
    }

    fun createImageLoader(context: Context): ImageLoader =
        ImageLoader.Builder(context.applicationContext)
            .okHttpClient(imageOkHttpClient)
            .crossfade(true)
            .allowRgb565(true)
            .respectCacheHeaders(false)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("gfg_image_cache"))
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .build()

    val gfgApi: GfgApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://communityapi.geeksforgeeks.org/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi).asLenient())
            .build()
            .create(GfgApiService::class.java)
    }
}
