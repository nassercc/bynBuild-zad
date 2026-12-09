package com.zad.dhakireen.data.content

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.IOException

/** قراءة ملفات assets الأصلية دون أي تعديل عليها. */
class AssetContentSource(private val context: Context) {

    val json = Json { ignoreUnknownKeys = true }

    fun exists(path: String): Boolean =
        try {
            context.assets.open(path).use { true }
        } catch (_: IOException) {
            false
        }

    fun readText(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    inline fun <reified T> decode(path: String): T =
        json.decodeFromString<T>(readText(path))

    fun categories(): List<CategoryDto> = decode("data/categories.json")
    fun contentEntries(): List<ContentEntryDto> = decode("data/content.json")
    fun books(): List<BookDto> = decode("data/books.json")
    fun contentFile(path: String): ContentFileDto = decode(path)
    fun toc(path: String): TocDto = decode(path)
    fun hifzIndex(): HifzIndexDto = decode("hifz_plan/index.json")
    fun hifzMonth(path: String): HifzMonthDto = decode(path)
}
