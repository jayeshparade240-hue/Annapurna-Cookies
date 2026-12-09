package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.DataSource
import coil.decode.ImageSource
import coil.disk.DiskCache
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.key.Keyer
import coil.memory.MemoryCache
import coil.request.ImageRequest
import coil.request.Options
import coil.size.Precision
import okio.Buffer

/**
 * Lightweight LRU cache of decoded Base64 payloads (capped at 6 MB) so reopening
 * product details or zooming an already-viewed Base64 image does not re-decode Base64.
 */
private object Base64BytesLruCache {
    private const val MAX_CACHE_BYTES = 6 * 1024 * 1024 // 6 MB

    private val cache = object : LruCache<String, ByteArray>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size.coerceAtLeast(1)
    }

    fun getOrDecode(key: String, source: String): ByteArray? {
        cache.get(key)?.let { return it }
        val decoded = decodeBase64ImageToByteArray(source) ?: return null
        if (decoded.size <= MAX_CACHE_BYTES / 2) {
            cache.put(key, decoded)
        }
        return decoded
    }
}

internal fun buildDataUriCacheKey(trimmedDataUri: String): String {
    val tail = if (trimmedDataUri.length > 24) {
        trimmedDataUri.substring(trimmedDataUri.length - 24)
    } else {
        trimmedDataUri
    }
    return "b64_${trimmedDataUri.length}_${trimmedDataUri.hashCode()}_$tail"
}

/**
 * Fast O(1) validation for whether an image string has a plausible non-empty payload
 * without running Base64 decoding on the Main/UI thread.
 */
fun hasValidImagePayload(source: String?): Boolean {
    val trimmed = source?.trim()?.takeIf { it.isNotEmpty() } ?: return false
    if (!trimmed.startsWith("data:image", ignoreCase = true)) return true
    val commaIndex = trimmed.indexOf(',')
    return commaIndex != -1 && commaIndex < trimmed.lastIndex
}

/**
 * Decodes a data:image/...;base64,... URI string into raw image bytes so Coil AsyncImage
 * can render owner-uploaded Base64 category and product images reliably.
 */
fun decodeBase64ImageToByteArray(source: String?): ByteArray? {
    val trimmed = source?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (!trimmed.startsWith("data:image", ignoreCase = true)) return null
    val commaIndex = trimmed.indexOf(',')
    if (commaIndex == -1 || commaIndex >= trimmed.lastIndex) return null
    val payload = trimmed.substring(commaIndex + 1).trim()
    if (payload.isEmpty()) return null
    return try {
        Base64.decode(payload, Base64.DEFAULT).takeIf { it.isNotEmpty() }
    } catch (_: IllegalArgumentException) {
        try {
            Base64.decode(payload, Base64.URL_SAFE).takeIf { it.isNotEmpty() }
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}

/**
 * Resolves an image source into either a decoded [ByteArray] (for data:image Base64 URIs)
 * or the trimmed URL string (for http/https URLs), returning null when blank or invalid.
 */
fun resolveAsyncImageModel(source: String?): Any? {
    val trimmed = source?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return if (trimmed.startsWith("data:image", ignoreCase = true)) {
        decodeBase64ImageToByteArray(trimmed)
    } else {
        trimmed
    }
}

private class DataUriKeyer : Keyer<Uri> {
    override fun key(data: Uri, options: Options): String? {
        if (!data.scheme.equals("data", ignoreCase = true)) return null
        val raw = data.toString().trim()
        return if (raw.startsWith("data:image", ignoreCase = true)) {
            buildDataUriCacheKey(raw)
        } else {
            null
        }
    }
}

private class DataUriFetcher(
    private val dataUri: String,
    private val options: Options
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        val trimmed = dataUri.trim()
        val key = buildDataUriCacheKey(trimmed)
        val bytes = Base64BytesLruCache.getOrDecode(key, trimmed) ?: return null
        val mimeType = trimmed
            .substringAfter("data:", missingDelimiterValue = "")
            .substringBefore(';', missingDelimiterValue = "")
            .trim()
            .takeIf { it.startsWith("image/", ignoreCase = true) }
        val buffer = Buffer().write(bytes)
        return SourceResult(
            source = ImageSource(buffer, options.context),
            mimeType = mimeType,
            dataSource = DataSource.MEMORY
        )
    }

    class Factory : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            if (!data.scheme.equals("data", ignoreCase = true)) return null
            val raw = data.toString().trimStart()
            return if (raw.startsWith("data:image", ignoreCase = true)) {
                DataUriFetcher(raw, options)
            } else {
                null
            }
        }
    }
}

/**
 * Shared singleton ImageLoader tuned for smooth scrolling:
 * - Off-main-thread Base64 decoding + automatic Bitmap downsampling via DataUriFetcher
 * - Compact deterministic MemoryCache keys so ByteArrays never cause cache misses
 * - 25% heap MemoryCache + 32 MB DiskCache for network URLs
 */
object CarePointImageLoader {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: build(context.applicationContext).also { instance = it }
        }
    }

    fun build(context: Context): ImageLoader {
        val appContext = context.applicationContext
        return ImageLoader.Builder(appContext)
            .components {
                add(DataUriKeyer())
                add(DataUriFetcher.Factory())
            }
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(appContext.cacheDir.resolve("carepoint_image_cache"))
                    .maxSizeBytes(32L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(false)
            .build()
    }
}

@Composable
fun CarePointAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    allowDownsampling: Boolean = true,
    placeholder: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val trimmedUrl = remember(imageUrl) { imageUrl?.trim()?.takeIf { it.isNotEmpty() } }
    val hasValidSource = remember(trimmedUrl) { hasValidImagePayload(trimmedUrl) }
    var hasLoadError by remember(trimmedUrl) { mutableStateOf(false) }
    var isLoaded by remember(trimmedUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (!hasValidSource || hasLoadError || !isLoaded) {
            placeholder()
        }

        if (hasValidSource && trimmedUrl != null && !hasLoadError) {
            val imageLoader = remember(context) { CarePointImageLoader.get(context) }
            val request = remember(context, trimmedUrl, allowDownsampling) {
                ImageRequest.Builder(context)
                    .data(trimmedUrl)
                    .precision(if (allowDownsampling) Precision.INEXACT else Precision.EXACT)
                    .allowHardware(true)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                imageLoader = imageLoader,
                contentDescription = contentDescription,
                contentScale = contentScale,
                onError = {
                    hasLoadError = true
                    isLoaded = false
                },
                onSuccess = {
                    hasLoadError = false
                    isLoaded = true
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
