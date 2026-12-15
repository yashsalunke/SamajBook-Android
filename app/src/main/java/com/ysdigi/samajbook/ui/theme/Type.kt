package com.ysdigi.samajbook.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.R

/** Website `font-sans` (body text, labels, buttons): Mukta. */
val SamajBodyFont: FontFamily = FontFamily(
    Font(R.font.mukta_regular, FontWeight.Normal),
    Font(R.font.mukta_medium, FontWeight.Medium),
    Font(R.font.mukta_semibold, FontWeight.SemiBold),
    Font(R.font.mukta_bold, FontWeight.Bold),
    Font(R.font.mukta_extrabold, FontWeight.ExtraBold),
)

/** Website `font-display` (headings h1-h3, `.section-title`, `.hr-h`): Tiro Devanagari Hindi. */
val SamajDisplayFont: FontFamily = FontFamily(
    Font(R.font.tiro_devanagari_hindi_regular, FontWeight.Normal),
)

/** Website `font-brand` (wordmark, `.hr-brand`): Yatra One. */
val SamajBrandFont: FontFamily = FontFamily(
    Font(R.font.yatra_one_regular, FontWeight.Normal),
)

private val BodyFont = SamajBodyFont
private val DisplayFont = SamajDisplayFont

/** Alias kept for existing callers; same as [SamajBrandFont]. */
val BrandFont: FontFamily = SamajBrandFont

/** Alias kept for existing callers; same as [SamajDisplayFont]. */
val DisplayFontFamily: FontFamily = SamajDisplayFont

val SamajBookTypography = Typography(
    displayLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 46.sp, lineHeight = 58.sp),
    headlineLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 33.sp),
    titleLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 33.sp),
    titleMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.6.sp),
)
