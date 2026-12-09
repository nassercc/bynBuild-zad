package com.zad.dhakireen.ui.boot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zad.dhakireen.ui.theme.AmiriFamily
import com.zad.dhakireen.ui.theme.NaskhFamily

/** شاشة تحقق مؤقتة للمرحلة الثانية: تثبت أن خط قراءة المحتوى يعمل. تُستبدل في المرحلة الرابعة. */
@Composable
fun BootScreen(viewModel: BootViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("زاد الذاكرين", style = MaterialTheme.typography.headlineLarge, fontFamily = AmiriFamily)
        when (val s = state) {
            BootState.Loading -> CircularProgressIndicator()
            is BootState.Failed -> Text("تعذّر تحميل المحتوى: ${s.message}")
            is BootState.Ready -> {
                val c = s.catalog
                Text("الأقسام: ${c.sections.size}", fontFamily = NaskhFamily)
                Text("ملفات المحتوى: ${c.sections.sumOf { it.entries.size }}")
                Text("الكتب المعروضة: ${c.shownBooks.size} (مخفية لعدم توفر PDF: ${c.hiddenBooks.size})")
                Text("أشهر خطة الحفظ المفهرسة: ${c.hifzMonths.size}")
                c.warnings.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
