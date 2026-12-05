package com.example.ui.hd2d.anim

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Runtime texture-memory telemetry snapshot for performance verification and budgeting.
 */
data class HdSpriteAtlasTelemetry(
    val loadedAtlasCount: Int,
    val residentBytes: Long,
    val maxCacheBytes: Long,
    val cacheHits: Int,
    val cacheMisses: Int,
    val evictionCount: Int,
) {
    val utilizationPercent: Float
        get() = if (maxCacheBytes <= 0L) 0f else (residentBytes.toFloat() / maxCacheBytes.toFloat()) * 100f
}

/**
 * Thread-safe, memory-bounded LRU Sprite-Sheet Atlas Store for HD Pixel-Art animation sheets.
 *
 * Performance & Memory Guarantees:
 * - Decodes transparent RGBA PNG atlases with `inScaled = false` and `Bitmap.Config.ARGB_8888`,
 *   preserving exact 1:1 pixel density without Android DPI auto-resampling bloat.
 * - Enforces a strict 64 MB LRU byte budget so high-fluidity 16-32 frame sequences and multi-unit
 *   combat prewarm stay resident without triggering OOM even on constrained Android devices.
 * - Gracefully handles uninitialized JVM/preview environments without throwing exceptions.
 */
object HdSpriteAtlasStore {
    const val MAX_CACHE_BYTES: Int = 64 * 1024 * 1024 // 64 MB hard ceiling

    @Volatile
    private var appContext: Context? = null

    private val hits = AtomicInteger(0)
    private val misses = AtomicInteger(0)
    private val evictions = AtomicInteger(0)

    private val cacheLock = Any()

    private val atlasCache: LruCache<Int, ImageBitmap> = object : LruCache<Int, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: Int, value: ImageBitmap): Int {
            val bytes = value.width.toLong() * value.height.toLong() * 4L
            return bytes.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        }

        override fun entryRemoved(
            evicted: Boolean,
            key: Int,
            oldValue: ImageBitmap,
            newValue: ImageBitmap?,
        ) {
            if (evicted) {
                evictions.incrementAndGet()
            }
        }
    }

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun isInitialized(): Boolean = appContext != null

    /**
     * Loads or retrieves a cached transparent RGBA sprite-sheet atlas by drawable resource ID.
     */
    fun loadAtlas(@DrawableRes drawableRes: Int): ImageBitmap? {
        if (drawableRes == 0) return null
        synchronized(cacheLock) {
            atlasCache.get(drawableRes)?.let { cached ->
                hits.incrementAndGet()
                return cached
            }
        }
        val ctx = appContext ?: return null
        misses.incrementAndGet()
        val decoded = runCatching {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inMutable = false
            }
            BitmapFactory.decodeResource(ctx.resources, drawableRes, opts)?.asImageBitmap()
        }.getOrNull() ?: return null

        synchronized(cacheLock) {
            atlasCache.put(drawableRes, decoded)
        }
        return decoded
    }

    /**
     * Pre-warms frequently used idle/combat atlases for a character package without blocking UI.
     */
    fun preloadSequences(pkg: HdCharacterAnimPackage, stateKeys: Collection<String>) {
        if (appContext == null) return
        val uniqueResIds = stateKeys
            .mapNotNull { key -> pkg.sequences[key]?.atlas?.drawableRes }
            .filter { it != 0 }
            .distinct()
        uniqueResIds.forEach { resId ->
            loadAtlas(resId)
        }
    }

    fun telemetry(): HdSpriteAtlasTelemetry {
        synchronized(cacheLock) {
            return HdSpriteAtlasTelemetry(
                loadedAtlasCount = atlasCache.snapshot().size,
                residentBytes = atlasCache.size().toLong(),
                maxCacheBytes = atlasCache.maxSize().toLong(),
                cacheHits = hits.get(),
                cacheMisses = misses.get(),
                evictionCount = evictions.get(),
            )
        }
    }

    /**
     * Trims the LRU atlas cache to at most [maxBytes] (used when leaving combat or under memory pressure).
     */
    fun trimToBudget(maxBytes: Int) {
        val safeTarget = maxBytes.coerceIn(0, MAX_CACHE_BYTES)
        synchronized(cacheLock) {
            atlasCache.trimToSize(safeTarget)
        }
    }

    /**
     * Releases a single atlas resource from the LRU cache (used for per-encounter / per-floor disposal).
     */
    fun releaseAtlas(@DrawableRes drawableRes: Int) {
        if (drawableRes == 0) return
        synchronized(cacheLock) {
            atlasCache.remove(drawableRes)
        }
    }

    /**
     * Releases all unique atlas resources referenced by the given character packages.
     */
    fun releasePackages(packages: Collection<HdCharacterAnimPackage>) {
        if (packages.isEmpty()) return
        val resIds = packages
            .flatMap { pkg -> pkg.sequences.values.map { it.atlas.drawableRes } }
            .distinct()
        synchronized(cacheLock) {
            resIds.forEach { resId ->
                if (resId != 0) atlasCache.remove(resId)
            }
        }
    }

    fun clear() {
        synchronized(cacheLock) {
            atlasCache.evictAll()
        }
        hits.set(0)
        misses.set(0)
        evictions.set(0)
    }
}
