package com.crickettrump.cards3d.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.crickettrump.cards3d.model.Cricketer
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

class CricketerRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()

    private val cachedCricketers: List<Cricketer> by lazy {
        val raw = context.assets.open("cricketers.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<Cricketer>>(raw)
    }

    fun getAllCricketers(): List<Cricketer> = cachedCricketers

    fun getById(id: String): Cricketer? = cachedCricketers.find { it.id == id }

    fun loadPortraitBitmap(portraitFile: String): Bitmap? {
        bitmapCache[portraitFile]?.let { return it }
        return try {
            context.assets.open("portraits/$portraitFile").use { stream ->
                BitmapFactory.decodeStream(stream)?.also { bmp ->
                    bitmapCache[portraitFile] = bmp
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
