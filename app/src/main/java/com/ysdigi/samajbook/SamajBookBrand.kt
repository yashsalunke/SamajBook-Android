package com.ysdigi.samajbook

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysdigi.samajbook.ui.theme.BrandFont
import com.ysdigi.samajbook.ui.theme.Cream
import com.ysdigi.samajbook.ui.theme.Gold100
import com.ysdigi.samajbook.ui.theme.Gold200
import com.ysdigi.samajbook.ui.theme.Gold300
import com.ysdigi.samajbook.ui.theme.Gold400
import com.ysdigi.samajbook.ui.theme.Gold500
import com.ysdigi.samajbook.ui.theme.Gold600
import com.ysdigi.samajbook.ui.theme.Ink500
import com.ysdigi.samajbook.ui.theme.Kumkum500
import com.ysdigi.samajbook.ui.theme.Kumkum600
import com.ysdigi.samajbook.ui.theme.Kumkum700
import com.ysdigi.samajbook.ui.theme.Kumkum800
import com.ysdigi.samajbook.ui.theme.Sandal

// ---------------------------------------------------------------------------
// Brand
// ---------------------------------------------------------------------------

private const val HEART_PATH =
    "M32 40.5s-7.5-4.6-7.5-9.7c0-2.6 2-4.5 4.4-4.5 1.3 0 2.5.6 3.1 1.7.6-1.1 1.8-1.7 3.1-1.7 2.4 0 4.4 1.9 4.4 4.5 0 5.1-7.5 9.7-7.5 9.7z"

/** SamajBook emblem drawn exactly like the website SVG (viewBox 64). */
@Composable
fun SamajBookMark(modifier: Modifier = Modifier) {
    val heart = remember { PathParser().parsePathString(HEART_PATH).toPath() }
    Canvas(modifier.shadow(2.dp, CircleShape, clip = false)) {
        val w = size.minDimension
        val u = w / 64f
        val c = center
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Kumkum500, Kumkum800),
                center = Offset(c.x, c.y - w / 2f + w * .38f),
                radius = w * .70f,
            ),
            radius = 31f * u,
            center = c,
        )
        drawCircle(
            color = Gold300.copy(alpha = .55f),
            radius = 28f * u,
            center = c,
            style = Stroke(width = 1f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.5f * u, 3f * u))),
        )
        val petalBrush = Brush.verticalGradient(
            listOf(Gold300, Gold500),
            startY = c.y - 26.5f * u,
            endY = c.y - 7.5f * u,
        )
        repeat(12) { k ->
            rotate(k * 30f, c) {
                drawOval(
                    brush = petalBrush,
                    topLeft = Offset(c.x - 5.2f * u, c.y - 17f * u - 9.5f * u),
                    size = Size(10.4f * u, 19f * u),
                    alpha = if (k % 2 == 1) .78f else 1f,
                )
            }
        }
        drawCircle(Cream, radius = w * .195f, center = c)
        translate(c.x - 32f * u, c.y - 32f * u) {
            scale(u, u, pivot = Offset.Zero) {
                drawPath(heart, Kumkum600)
            }
        }
    }
}

/** Logo: mark + "समाजBook" wordmark (+ optional uppercase tagline). Header uses markSize 36dp, public pages 40dp. */
@Composable
fun SamajBookLogo(
    modifier: Modifier = Modifier,
    light: Boolean = false,
    tagline: Boolean = false,
    markSize: Dp = 36.dp,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        SamajBookMark(Modifier.size(markSize))
        Spacer(Modifier.width(10.dp))
        Column {
            MaterialText(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = if (light) Cream else Kumkum700)) { append("समाज") }
                    withStyle(SpanStyle(color = if (light) Gold300 else Gold600)) { append("Book") }
                },
                fontFamily = BrandFont,
                fontSize = 21.6.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
            )
            if (tagline) {
                Text(
                    localizedText("धोबी समाज · अपना परिवार").uppercase(),
                    modifier = Modifier.padding(top = 4.dp),
                    color = if (light) Gold200 else Ink500,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Website brand illustrations (vector drawables + copied raster photos). */
enum class BrandArt(@param:DrawableRes val resId: Int) {
    Logo(R.drawable.brand_logo),
    Diya(R.drawable.brand_diya),
    Toran(R.drawable.brand_toran),
    ToranStrip(R.drawable.brand_toran_strip),
    Rangoli(R.drawable.brand_rangoli),
    Kalash(R.drawable.brand_kalash),
    GaneshDrawing(R.drawable.brand_ganesh),
    SantDrawing(R.drawable.brand_sant_portrait),
    Marigold(R.drawable.brand_marigold),
    BroomGadga(R.drawable.brand_broom_gadga),
    BroomGadgaLight(R.drawable.brand_broom_gadga_light),
    Clothesline(R.drawable.brand_clothesline),
    Ganesh(R.drawable.ganesh_640),
    GaneshSmall(R.drawable.ganesh_240),
    SantGadgeMaharaj(R.drawable.sant_gadge_maharaj),
    HeroCouple(R.drawable.landing_hero_couple),
    HeroCoupleSmall(R.drawable.landing_hero_couple_sm),
    GaneshTurn1(R.drawable.landing_ganesh_turn_1),
    GaneshTurn2(R.drawable.landing_ganesh_turn_2),
    GaneshTurn3(R.drawable.landing_ganesh_turn_3),
    GaneshTurn4(R.drawable.landing_ganesh_turn_4),
    Baraat(R.drawable.landing_baraat),
    HaldiKunku(R.drawable.landing_haldi_kunku),
    HaldiCouple(R.drawable.landing_haldi_couple),
    RitualNath(R.drawable.landing_ritual_nath),
    Pheta(R.drawable.landing_pheta),
    Mangalsutra(R.drawable.landing_mangalsutra),
    Kumkum(R.drawable.landing_kumkum),
    ShubhMangal(R.drawable.landing_shubh_mangal),
}

/** Draws a [BrandArt] image. [contentDescription] (if any) is localized. */
@Composable
fun BrandIllustration(
    art: BrandArt,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
    alpha: Float = 1f,
    tint: Color? = null,
) {
    Image(
        painter = painterResource(art.resId),
        contentDescription = contentDescription?.let { localizedText(it) },
        modifier = modifier,
        contentScale = contentScale,
        alignment = alignment,
        alpha = alpha,
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}

/** Full-width repeating marigold + mango-leaf toran garland (website auth panel / footer / pages header). */
@Composable
fun ToranGarland(modifier: Modifier = Modifier, height: Dp = 36.dp) {
    val painter = painterResource(R.drawable.brand_toran)
    Canvas(modifier.fillMaxWidth().height(height)) {
        val h = size.height
        val tileW = h * 100f / 96f
        if (tileW <= 0f) return@Canvas
        val count = (size.width / tileW).toInt() + 1
        val startX = (size.width - count * tileW) / 2f
        repeat(count) { i ->
            translate(left = startX + i * tileW) {
                with(painter) { draw(Size(tileW, h)) }
            }
        }
    }
}

/** Small header garland strip: gold / kumkum dots every 20dp (6dp tall). */
@Composable
fun GarlandDots(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(6.dp)) {
        val step = 20.dp.toPx()
        val r = 2.2.dp.toPx()
        val cy = 3.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawCircle(Gold500.copy(alpha = .7f), radius = r, center = Offset(x + 5.dp.toPx(), cy))
            drawCircle(Kumkum500.copy(alpha = .7f), radius = r, center = Offset(x + 15.dp.toPx(), cy))
            x += step
        }
    }
}

/**
 * Rangoli section divider with fading hairlines (website `x-brand.rangoli`): 36dp mandala drawn in the
 * line colour (keeps the cream centre highlight), 12dp gaps and flex-1 hairlines capped at 9rem.
 */
@Composable
fun RangoliDivider(modifier: Modifier = Modifier, light: Boolean = false, centered: Boolean = true) {
    val line = if (light) Gold300 else Gold500
    val hair = line.copy(alpha = .6f)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        if (centered) {
            Box(
                Modifier.weight(1f).widthIn(max = 144.dp).height(1.dp)
                    .background(Brush.horizontalGradient(0f to Color.Transparent, .5f to hair, 1f to hair)),
            )
            Spacer(Modifier.width(12.dp))
        }
        RangoliMandala(line, Modifier.size(36.dp))
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier.weight(1f).widthIn(max = 144.dp).height(1.dp)
                .background(Brush.horizontalGradient(0f to hair, .5f to hair, 1f to Color.Transparent)),
        )
    }
}

/** The rangoli.blade.php svg (viewBox -30..30, 8 petals) drawn in [color] with a cream centre. */
@Composable
private fun RangoliMandala(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 60f
        val c = center
        repeat(8) { k ->
            rotate(k * 45f, pivot = c) {
                drawOval(
                    color.copy(alpha = .9f),
                    topLeft = Offset(c.x - 4.4f * unit, c.y + (-17f - 9f) * unit),
                    size = Size(8.8f * unit, 18f * unit),
                )
            }
            rotate(k * 45f + 22.5f, pivot = c) {
                drawCircle(color, radius = 1.7f * unit, center = Offset(c.x, c.y - 26.5f * unit))
            }
        }
        drawCircle(color, radius = 7.5f * unit, center = c)
        drawCircle(Cream.copy(alpha = .9f), radius = 3.4f * unit, center = c)
    }
}

/** Sant Gadge Maharaj portrait in the website's arched 3:4 frame with the "१८७६ – १९५६" badge. */
@Composable
fun SantPortraitFrame(modifier: Modifier = Modifier) {
    val arch = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 8, bottomEndPercent = 8)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .softShadow(arch)
                .border(BorderStroke(3.dp, Kumkum700), arch)
                .padding(5.dp)
                .border(BorderStroke(1.5.dp, Gold400.copy(alpha = .8f)), arch)
                .clip(arch)
                .background(Brush.verticalGradient(listOf(Gold100, Sandal))),
        ) {
            BrandIllustration(
                BrandArt.SantGadgeMaharaj,
                Modifier.fillMaxSize(),
                contentDescription = localizedText("संत गाडगे महाराज"),
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
            )
        }
        Row(
            Modifier
                .offset(y = (-14).dp)
                .softShadow(CircleShape)
                .clip(CircleShape)
                .background(Kumkum700)
                .border(1.dp, Gold300.copy(alpha = .6f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BrandIllustration(BrandArt.Marigold, Modifier.size(14.dp))
            Text("१८७६ – १९५६", color = Gold200, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
