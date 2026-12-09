package com.zad.dhakireen.data.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray

/*
 * نماذج تطابق ملفات المحتوى الأصلية حرفيًا. للقراءة فقط:
 * لا يُعدَّل أي نص أو عدد أو معرّف بعد قراءته.
 */

@Serializable
data class CategoryDto(
    val id: String,
    val title: String,
    val order: Int = 0,
    val collapsed: Boolean = false,
)

@Serializable
data class ContentEntryDto(
    val category: String,
    val title: String,
    val subtitle: String? = null,
    val icon: String? = null,
    val badge: String? = null,
    val file: String,
)

@Serializable
data class ItemDto(
    val type: String,               // prayer | dhikr | section_title
    val text: String,
    val repeatLabel: String? = null,
    val targetCount: Int = 0,       // 0 = لا عدد محدد في المصدر
    val note: String? = null,
    val id: String,                 // معرّف ثابت، مفتاح العدادات والمفضلة
)

@Serializable
data class ContentFileDto(
    val file: String,
    val headerTitle: String,
    val items: List<ItemDto>,
)

@Serializable
data class BookDto(
    val title: String,
    val subtitle: String? = null,
    val icon: String? = null,
    val file: String,
)

@Serializable
data class TocItemDto(val title: String, val page: Int)

@Serializable
data class TocDto(val items: List<TocItemDto> = emptyList())

@Serializable
data class HifzMonthRefDto(
    val month: Int,
    val title: String,
    val subtitle: String? = null,
    val file: String,
)

@Serializable
data class HifzIndexDto(val totalMonths: Int, val months: List<HifzMonthRefDto>)

@Serializable
data class HifzMonthDto(
    val month: Int,
    val title: String,
    val subtitle: String? = null,
    val isPlaceholder: Boolean = false,
    val note: String? = null,
    val days: JsonArray = JsonArray(emptyList()),
)
