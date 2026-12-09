package com.zad.dhakireen.data.content

data class Section(val category: CategoryDto, val entries: List<ContentEntryDto>)

data class Catalog(
    val sections: List<Section>,
    val shownBooks: List<BookDto>,
    val hiddenBooks: List<BookDto>,   // مفهرسة لكن ملف PDF غير متوفر: لا تُعرض ولا تُحذف
    val hifzMonths: List<HifzMonthRefDto>,
    val warnings: List<String>,
)

class ContentRepository(private val source: AssetContentSource) {

    /**
     * يبني فهرس المحتوى. ترتيب العناصر كما في الملف الأصلي.
     * الأقسام الفارغة لا تظهر، والملفات الناقصة تُسجَّل كتحذير دون انهيار.
     * الفهرس الأساسي (categories/content) إن تعذّر قراءته يُرمى الخطأ ليعرضه الغلاف.
     */
    fun loadCatalog(): Catalog {
        val warnings = mutableListOf<String>()

        val categories = source.categories().sortedBy { it.order }
        val entries = source.contentEntries()
        val knownIds = categories.map { it.id }.toSet()

        entries.filter { it.category !in knownIds }
            .forEach { warnings += "قسم غير معرّف: ${it.category} (${it.file})" }

        val available = entries.filter { e ->
            source.exists(e.file).also { ok -> if (!ok) warnings += "ملف محتوى مفقود: ${e.file}" }
        }

        val sections = categories.mapNotNull { c ->
            available.filter { it.category == c.id }.takeIf { it.isNotEmpty() }?.let { Section(c, it) }
        }

        val books = runCatching { source.books() }
            .getOrElse { warnings += "تعذّر قراءة books.json"; emptyList() }
        val (shown, hidden) = books.partition { source.exists(it.file) }

        val hifz = runCatching { source.hifzIndex().months }
            .getOrElse { warnings += "تعذّر قراءة فهرس خطة الحفظ"; emptyList() }

        return Catalog(sections, shown, hidden, hifz, warnings)
    }
}
