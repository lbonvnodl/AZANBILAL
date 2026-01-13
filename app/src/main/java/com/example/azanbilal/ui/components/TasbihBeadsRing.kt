package com.example.azanbilal.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun TasbihBeadsRing(
    modifier: Modifier,
    beads: Int = 33, // عدد الخرز البيضاء/الذهبية فقط
    progress: Int,
    shimmerKey: Int
) {
    var shimmerAlpha by remember { mutableFloatStateOf(0f) }
    // نبدأ من beads - 1 لكي تصبح 0 عند أول ضغطة
    var shimmerGoldIndex by remember { mutableIntStateOf(beads - 1) }

    // عند تصفير العداد: نرجّع المؤشر للبداية
    LaunchedEffect(progress) {
        if (progress == 0) shimmerGoldIndex = beads - 1
    }

    // عند كل ضغط: تحرك اللمعة خرزة-خرزة على الذهب فقط
    LaunchedEffect(shimmerKey) {
        if (shimmerKey > 0) {
            shimmerGoldIndex = (shimmerGoldIndex + 1) % beads
            shimmerAlpha = 1f
            delay(220)
            shimmerAlpha = 0f
        }
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minSide = min(size.width, size.height)
        val ringRadius = minSide * 0.42f
        val beadRadius = minSide * 0.035f

        val pendantAngle = (55f / 180f) * PI.toFloat() // زاوية أسفل-يمين ثابتة

        // 33 ذهب + 2 سود + 1 Gap = 36 Slots
        val totalSlots = 36
        val SLOT_GAP = 0
        val SLOT_GOLD = 1
        val SLOT_BLACK = 2

        val slotTypes = IntArray(totalSlots)
        val goldIndexToSlot = IntArray(beads)

        var whitePlaced = 0
        var blackPlaced = 0

        for (slot in 0 until totalSlots) {
            if (slot == 0) {
                slotTypes[slot] = SLOT_GAP
                continue
            }

            val shouldBlack = (whitePlaced == 11 && blackPlaced == 0) ||
                             (whitePlaced == 22 && blackPlaced == 1)

            if (shouldBlack) {
                slotTypes[slot] = SLOT_BLACK
                blackPlaced++
            } else {
                slotTypes[slot] = SLOT_GOLD
                if (whitePlaced < beads) {
                    goldIndexToSlot[whitePlaced] = slot
                    whitePlaced++
                }
            }
        }

        // رسم الخيط الخلفي
        drawCircle(
            color = Color.Black.copy(alpha = 0.22f),
            radius = ringRadius,
            center = Offset(cx, cy),
            style = Stroke(width = beadRadius * 0.40f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = ringRadius,
            center = Offset(cx, cy),
            style = Stroke(width = beadRadius * 0.18f, cap = StrokeCap.Round)
        )

        val centersBySlot = ArrayList<Offset>(totalSlots)
        for (slot in 0 until totalSlots) {
            val angle = pendantAngle + (2f * PI.toFloat() * slot / totalSlots)
            centersBySlot.add(Offset(cx + ringRadius * cos(angle), cy + ringRadius * sin(angle)))
        }

        // رسم الخرز: تخطي الـGap
        for (slot in 0 until totalSlots) {
            if (slotTypes[slot] == SLOT_GAP) continue

            val center = centersBySlot[slot]
            val isBlack = slotTypes[slot] == SLOT_BLACK

            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isBlack)
                        listOf(Color(0xFF3A3A42), Color(0xFF0B0B0E), Color.Black)
                    else
                        listOf(Color(0xFFFFF1C7), Color(0xFFD6B05A), Color(0xFF8A6A2F)),
                    center = Offset(center.x - beadRadius * 0.35f, center.y - beadRadius * 0.35f),
                    radius = beadRadius * 2.2f
                ),
                radius = beadRadius,
                center = center
            )
            // Specular
            drawCircle(
                color = Color.White.copy(alpha = if (isBlack) 0.22f else 0.28f),
                radius = beadRadius * 0.22f,
                center = Offset(center.x - beadRadius * 0.28f, center.y - beadRadius * 0.28f)
            )
        }

        // اللمعة الذهبية (على الذهب فقط)
        if (shimmerAlpha > 0f) {
            val slotIdx = goldIndexToSlot[shimmerGoldIndex]
            val target = centersBySlot[slotIdx]
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF1C7).copy(alpha = 0.85f * shimmerAlpha), Color.Transparent),
                    center = Offset(target.x - beadRadius * 0.15f, target.y - beadRadius * 0.15f),
                    radius = beadRadius * 2.7f
                ),
                radius = beadRadius * 1.4f,
                center = target
            )
        }

        // مرساة الشرابة (Gap Slot)
        val headAnchor = centersBySlot[0]
        drawCircle(
            color = Color.Black.copy(alpha = 0.35f),
            radius = beadRadius * 0.55f,
            center = headAnchor,
            style = Stroke(width = beadRadius * 0.18f, cap = StrokeCap.Round)
        )

        // السلسلة المتدلية
        val chainEnd = Offset(headAnchor.x + beadRadius * 0.6f, headAnchor.y + minSide * 0.11f)
        drawLine(color = Color.Black.copy(alpha = 0.3f), start = headAnchor, end = chainEnd, strokeWidth = beadRadius * 0.2f, cap = StrokeCap.Round)

        val pendantR = beadRadius * 0.85f
        for (i in 1..3) {
            val dist = pendantR * (i * 1.25f)
            val pPos = Offset(chainEnd.x, chainEnd.y + dist)
            val isB = (i == 2)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isB) listOf(Color(0xFF3A3A42), Color(0xFF0B0B0E), Color.Black)
                    else listOf(Color(0xFFFFF1C7), Color(0xFFD6B05A), Color(0xFF8A6A2F)),
                    radius = pendantR * 2.2f
                ),
                radius = pendantR,
                center = pPos
            )
        }
    }
}
