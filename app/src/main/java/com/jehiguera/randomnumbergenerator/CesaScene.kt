package com.jehiguera.randomnumbergenerator

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun CesaScene(topic: CesaTopic?, mascot: @Composable () -> Unit) {
    Crossfade(targetState = topic, label = "cesa-theme") { scene ->
        val color = when (scene) {
            CesaTopic.MOSFET -> Color(0xFF61D8A7)
            CesaTopic.BJT -> Color(0xFFFFA593)
            CesaTopic.LM317 -> Color(0xFFFFD199)
            CesaTopic.TL431 -> Color(0xFFCAB6FF)
            CesaTopic.BUCK -> Color(0xFF95DDF6)
            CesaTopic.SOLAR -> Color(0xFFF9D86E)
            CesaTopic.BATTERY -> Color(0xFFA9E785)
            CesaTopic.OPAMP -> Color(0xFFFFA9D9)
            null -> Color(0xFFB7DCFF)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF16233A), contentColor = Color(0xFFF5F8FF)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircuitArt(scene, color, Modifier.size(72.dp))
                Column(
                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CESA · UPC", color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        mascot()
                    }
                    Text(scene?.title ?: "Laboratorio al azar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (scene != null) Text(scene.tags, style = MaterialTheme.typography.labelSmall, color = color)
                    Text(scene?.message ?: "Cada sorteo enciende una escena distinta de electrónica.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun CircuitArt(topic: CesaTopic?, ink: Color, modifier: Modifier) {
    Canvas(modifier) {
        val scale = size.minDimension / 100f
        val width = 3.2f * scale
        fun p(x: Number, y: Number) = Offset(x.toFloat() * scale, y.toFloat() * scale)
        fun wire(vararg points: Pair<Int, Int>) {
            points.asList().zipWithNext().forEach { (a, b) ->
                drawLine(ink, p(a.first, a.second), p(b.first, b.second), width)
            }
        }
        fun box(x: Int, y: Int, w: Int, h: Int) =
            drawRect(ink, p(x, y), Size(w * scale, h * scale), style = Stroke(width))
        fun dot(x: Int, y: Int, r: Int = 3) = drawCircle(ink, r * scale, p(x, y))
        fun signPlus(x: Int, y: Int) {
            wire(x - 4 to y, x + 4 to y)
            wire(x to y - 4, x to y + 4)
        }
        fun triangle(x: Int, y: Int, w: Int, h: Int) {
            val shape = Path().apply {
                moveTo(x * scale, y * scale)
                lineTo((x + w) * scale, (y + h / 2f) * scale)
                lineTo(x * scale, (y + h) * scale)
                close()
            }
            drawPath(shape, ink, style = Stroke(width))
        }
        drawRoundRect(Color(0xFF243552), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14 * scale))
        for (x in 12..88 step 12) for (y in 12..88 step 12) {
            drawCircle(ink.copy(alpha = .14f), 1.2f * scale, p(x, y))
        }
        when (topic) {
            CesaTopic.MOSFET -> {
                wire(14 to 50, 37 to 50, 37 to 30)
                wire(37 to 50, 37 to 70)
                wire(47 to 32, 47 to 68)
                wire(47 to 34, 72 to 34, 72 to 16)
                wire(47 to 66, 72 to 66, 72 to 84)
                wire(70 to 50, 52 to 50, 58 to 45)
                wire(52 to 50, 58 to 55)
                dot(14, 50); dot(72, 16); dot(72, 84)
            }
            CesaTopic.BJT -> {
                drawCircle(ink.copy(alpha = .45f), 33 * scale, p(50, 50), style = Stroke(width))
                wire(14 to 50, 37 to 50)
                wire(37 to 31, 37 to 69)
                wire(38 to 44, 67 to 26, 67 to 15)
                wire(38 to 56, 67 to 75, 67 to 86)
                wire(54 to 68, 63 to 72, 60 to 62)
                dot(14, 50); dot(67, 15); dot(67, 86)
            }
            CesaTopic.LM317 -> {
                box(28, 27, 44, 36)
                wire(10 to 45, 28 to 45)
                wire(72 to 45, 90 to 45)
                wire(50 to 63, 50 to 83)
                wire(36 to 46, 45 to 46, 49 to 38, 55 to 52, 59 to 46, 65 to 46)
                dot(10, 45); dot(90, 45); dot(50, 83)
            }
            CesaTopic.TL431 -> {
                wire(58 to 14, 58 to 35)
                triangle(45, 35, 25, 30)
                wire(70 to 34, 70 to 66)
                wire(58 to 65, 58 to 84)
                wire(12 to 63, 26 to 63, 26 to 52, 44 to 52)
                dot(58, 14); dot(58, 84); dot(12, 63)
                signPlus(79, 19)
            }
            CesaTopic.BUCK -> {
                wire(10 to 68, 22 to 68, 22 to 30, 34 to 30, 34 to 68, 47 to 68)
                wire(47 to 68, 47 to 56, 55 to 49, 62 to 56, 68 to 49, 75 to 56, 82 to 49, 90 to 56, 90 to 68)
                dot(10, 68); dot(90, 68)
            }
            CesaTopic.SOLAR -> {
                drawCircle(ink, 9 * scale, p(77, 22), style = Stroke(width))
                wire(77 to 7, 77 to 10); wire(91 to 22, 96 to 22)
                wire(66 to 12, 62 to 8); wire(87 to 12, 91 to 8)
                wire(16 to 50, 73 to 50, 84 to 78, 10 to 78, 16 to 50)
                wire(13 to 64, 78 to 64)
                wire(34 to 50, 32 to 78); wire(51 to 50, 55 to 78)
                wire(47 to 78, 47 to 89); wire(35 to 89, 59 to 89)
            }
            CesaTopic.BATTERY -> {
                box(13, 30, 68, 42); box(81, 43, 7, 16)
                drawRect(ink.copy(alpha = .22f), p(19, 36), Size(52 * scale, 30 * scale))
                wire(27 to 51, 35 to 51)
                signPlus(63, 51)
                wire(48 to 40, 42 to 52, 50 to 52, 44 to 61)
            }
            CesaTopic.OPAMP -> {
                triangle(31, 21, 51, 56)
                wire(11 to 36, 31 to 36); wire(11 to 61, 31 to 61)
                wire(82 to 49, 93 to 49)
                signPlus(44, 36); wire(40 to 61, 48 to 61)
                dot(11, 36); dot(11, 61); dot(93, 49)
            }
            null -> {
                box(29, 29, 42, 42)
                for (y in listOf(36, 50, 64)) {
                    wire(13 to y, 29 to y); wire(71 to y, 87 to y)
                    dot(13, y, 2); dot(87, y, 2)
                }
                wire(52 to 39, 43 to 51, 55 to 51, 48 to 62)
            }
        }
    }
}
