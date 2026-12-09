package com.zad.dhakireen.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.zad.dhakireen.R

/** Amiri: للعناوين والعبارات المميزة. */
val AmiriFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

/** Noto Naskh Arabic: للنصوص والأذكار. */
val NaskhFamily = FontFamily(
    Font(R.font.noto_naskh_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_medium, FontWeight.Medium),
    Font(R.font.noto_naskh_semibold, FontWeight.SemiBold),
    Font(R.font.noto_naskh_bold, FontWeight.Bold),
)
