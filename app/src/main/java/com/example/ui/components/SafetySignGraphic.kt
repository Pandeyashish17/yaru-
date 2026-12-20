package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SafetySign
import com.example.data.SafetySignShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SafetyRed = Color(0xFFD62828)
private val SafetyYellow = Color(0xFFF6C90E)
private val SafetyBlue = Color(0xFF1565C0)
private val SafetyGreen = Color(0xFF1B8A5A)
private val SafetyInk = Color(0xFF161618)
private val CarePaper = Color(0xFFF7F7F5)
private val CareBorder = Color(0xFF2B2D30)
private val InfoSlate = Color(0xFF1E3A5F)

private val SlashedCareKeys = setOf(
    "no_wash", "no_bleach", "no_tumble", "no_iron",
    "no_stack", "no_hook", "no_knife", "e_waste"
)

@Composable
fun SafetySignGraphic(
    sign: SafetySign,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val scale = size.value / 56f
    val iconSize = (when (sign.shape) {
        SafetySignShape.WARNING_TRIANGLE, SafetySignShape.GHS_DIAMOND -> 21f
        SafetySignShape.PROHIBITION_CIRCLE -> 24f
        SafetySignShape.MANDATORY_CIRCLE, SafetySignShape.TRAFFIC_REG_CIRCLE -> 26f
        SafetySignShape.EMERGENCY_SQUARE, SafetySignShape.FIRE_SQUARE -> 26f
        SafetySignShape.INFO_SQUARE -> 27f
        SafetySignShape.CARE_SQUARE -> 25f
        SafetySignShape.STOP_OCTAGON, SafetySignShape.YIELD_TRIANGLE, SafetySignShape.SPEED_CIRCLE -> 22f
    } * scale).dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val minDim = minOf(w, h)
            val cx = w / 2f
            val cy = h / 2f

            when (sign.shape) {
                SafetySignShape.PROHIBITION_CIRCLE -> {
                    val radius = minDim * 0.45f
                    val ringStroke = minDim * 0.11f
                    drawCircle(color = Color.White, radius = radius, center = Offset(cx, cy))
                    drawCircle(
                        color = SafetyRed,
                        radius = radius - ringStroke * 0.35f,
                        center = Offset(cx, cy),
                        style = Stroke(width = ringStroke)
                    )
                }

                SafetySignShape.WARNING_TRIANGLE -> {
                    val pad = minDim * 0.08f
                    val path = Path().apply {
                        moveTo(cx, pad)
                        lineTo(w - pad, h - pad)
                        lineTo(pad, h - pad)
                        close()
                    }
                    drawPath(path = path, color = SafetyYellow)
                    drawPath(
                        path = path,
                        color = SafetyInk,
                        style = Stroke(width = minDim * 0.075f, join = StrokeJoin.Round, cap = StrokeCap.Round)
                    )
                }

                SafetySignShape.GHS_DIAMOND -> {
                    val pad = minDim * 0.08f
                    val path = Path().apply {
                        moveTo(cx, pad)
                        lineTo(w - pad, cy)
                        lineTo(cx, h - pad)
                        lineTo(pad, cy)
                        close()
                    }
                    drawPath(path = path, color = Color.White)
                    drawPath(
                        path = path,
                        color = SafetyRed,
                        style = Stroke(width = minDim * 0.085f, join = StrokeJoin.Round)
                    )
                }

                SafetySignShape.MANDATORY_CIRCLE, SafetySignShape.TRAFFIC_REG_CIRCLE -> {
                    val radius = minDim * 0.46f
                    drawCircle(color = SafetyBlue, radius = radius, center = Offset(cx, cy))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = radius * 0.88f,
                        center = Offset(cx, cy),
                        style = Stroke(width = minDim * 0.03f)
                    )
                }

                SafetySignShape.EMERGENCY_SQUARE -> {
                    val pad = minDim * 0.06f
                    val corner = minDim * 0.14f
                    drawRoundRect(
                        color = SafetyGreen,
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2f, h - pad * 2f),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.72f),
                        topLeft = Offset(pad + minDim * 0.06f, pad + minDim * 0.06f),
                        size = Size(w - (pad + minDim * 0.06f) * 2f, h - (pad + minDim * 0.06f) * 2f),
                        cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
                        style = Stroke(width = minDim * 0.025f)
                    )
                }

                SafetySignShape.FIRE_SQUARE -> {
                    val pad = minDim * 0.06f
                    val corner = minDim * 0.14f
                    drawRoundRect(
                        color = SafetyRed,
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2f, h - pad * 2f),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.78f),
                        topLeft = Offset(pad + minDim * 0.06f, pad + minDim * 0.06f),
                        size = Size(w - (pad + minDim * 0.06f) * 2f, h - (pad + minDim * 0.06f) * 2f),
                        cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
                        style = Stroke(width = minDim * 0.025f)
                    )
                }

                SafetySignShape.STOP_OCTAGON -> {
                    val radius = minDim * 0.46f
                    val oct = Path().apply {
                        for (i in 0 until 8) {
                            val angle = (22.5 + i * 45.0) * PI / 180.0
                            val px = cx + (radius * cos(angle)).toFloat()
                            val py = cy + (radius * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(oct, color = SafetyRed)
                    drawPath(
                        oct,
                        color = Color.White,
                        style = Stroke(width = minDim * 0.045f, join = StrokeJoin.Round)
                    )
                }

                SafetySignShape.YIELD_TRIANGLE -> {
                    val pad = minDim * 0.09f
                    val path = Path().apply {
                        moveTo(pad, pad)
                        lineTo(w - pad, pad)
                        lineTo(cx, h - pad)
                        close()
                    }
                    drawPath(path, color = Color.White)
                    drawPath(
                        path,
                        color = SafetyRed,
                        style = Stroke(width = minDim * 0.10f, join = StrokeJoin.Round)
                    )
                }

                SafetySignShape.SPEED_CIRCLE -> {
                    val radius = minDim * 0.45f
                    val ringStroke = minDim * 0.105f
                    drawCircle(color = Color.White, radius = radius, center = Offset(cx, cy))
                    drawCircle(
                        color = SafetyRed,
                        radius = radius - ringStroke * 0.35f,
                        center = Offset(cx, cy),
                        style = Stroke(width = ringStroke)
                    )
                }

                SafetySignShape.INFO_SQUARE -> {
                    val pad = minDim * 0.06f
                    val corner = minDim * 0.16f
                    drawRoundRect(
                        color = if (sign.iconKey == "smoking_area") Color(0xFF455A64) else InfoSlate,
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2f, h - pad * 2f),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                }

                SafetySignShape.CARE_SQUARE -> {
                    val pad = minDim * 0.06f
                    val corner = minDim * 0.14f
                    drawRoundRect(
                        color = CarePaper,
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2f, h - pad * 2f),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawRoundRect(
                        color = CareBorder,
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2f, h - pad * 2f),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = minDim * 0.04f)
                    )
                }
            }
        }

        // Inner symbol / badge text
        when (sign.shape) {
            SafetySignShape.STOP_OCTAGON -> {
                Text(
                    text = sign.badgeText.ifBlank { "STOP" },
                    color = Color.White,
                    fontSize = (13f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }

            SafetySignShape.YIELD_TRIANGLE -> {
                Text(
                    text = sign.badgeText.ifBlank { "양보" },
                    color = SafetyInk,
                    fontSize = (10f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.offset(y = (-6f * scale).dp),
                    maxLines = 1
                )
            }

            SafetySignShape.SPEED_CIRCLE -> {
                Text(
                    text = sign.badgeText.ifBlank { "50" },
                    color = SafetyInk,
                    fontSize = (if (sign.badgeText.length >= 3) 14f else 17f).let { (it * scale).sp },
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }

            SafetySignShape.WARNING_TRIANGLE -> {
                Icon(
                    imageVector = resolveSafetySignIcon(sign.iconKey),
                    contentDescription = null,
                    tint = SafetyInk,
                    modifier = Modifier
                        .size(iconSize)
                        .offset(y = (5f * scale).dp)
                )
            }

            SafetySignShape.PROHIBITION_CIRCLE -> {
                if (sign.badgeText.isNotBlank()) {
                    Text(
                        text = sign.badgeText,
                        color = SafetyInk,
                        fontSize = (18f * scale).sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = resolveSafetySignIcon(sign.iconKey),
                        contentDescription = null,
                        tint = SafetyInk,
                        modifier = Modifier.size(iconSize)
                    )
                }
                // Crisp diagonal prohibition slash drawn on top of pictogram
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val m = minOf(this.size.width, this.size.height)
                    val offset = m * 0.21f
                    drawLine(
                        color = SafetyRed,
                        start = Offset(offset, offset),
                        end = Offset(this.size.width - offset, this.size.height - offset),
                        strokeWidth = m * 0.105f,
                        cap = StrokeCap.Round
                    )
                }
            }

            SafetySignShape.EMERGENCY_SQUARE, SafetySignShape.FIRE_SQUARE -> {
                val badge = sign.badgeText
                if (badge == "AED" || badge == "119" || badge == "O₂" || badge == "CO₂" || badge == "GAS" || badge == "+") {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = (when (badge.length) {
                            1 -> 26f
                            2 -> 16f
                            else -> 13f
                        } * scale).sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                } else if (badge.isNotBlank()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = resolveSafetySignIcon(sign.iconKey),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((21f * scale).dp)
                        )
                        Text(
                            text = badge,
                            color = Color.White,
                            fontSize = (12f * scale).sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = (12f * scale).sp
                        )
                    }
                } else {
                    Icon(
                        imageVector = resolveSafetySignIcon(sign.iconKey),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }

            SafetySignShape.INFO_SQUARE -> {
                val badge = sign.badgeText
                if (badge == "P" || badge == "H" || badge == "i" || badge == "₩" || badge == "Rx" || badge == "ATM" || badge == "EV" || badge == "↱") {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = (when (badge.length) {
                            1 -> 24f
                            2 -> 18f
                            else -> 13f
                        } * scale).sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = resolveSafetySignIcon(sign.iconKey),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }

            SafetySignShape.CARE_SQUARE -> {
                val badge = sign.badgeText
                if (badge.isNotBlank() && badge != "•" && badge != "·" && badge != "···" && badge != "△") {
                    Text(
                        text = badge,
                        color = CareBorder,
                        fontSize = (when {
                            badge.length <= 2 -> 16f
                            badge.length == 3 -> 13f
                            else -> 11f
                        } * scale).sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = resolveSafetySignIcon(sign.iconKey),
                        contentDescription = null,
                        tint = CareBorder,
                        modifier = Modifier.size(iconSize)
                    )
                }
                if (sign.iconKey in SlashedCareKeys) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val m = minOf(this.size.width, this.size.height)
                        val p = m * 0.22f
                        drawLine(
                            color = SafetyRed,
                            start = Offset(p, p),
                            end = Offset(this.size.width - p, this.size.height - p),
                            strokeWidth = m * 0.065f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = SafetyRed,
                            start = Offset(this.size.width - p, p),
                            end = Offset(p, this.size.height - p),
                            strokeWidth = m * 0.065f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            SafetySignShape.GHS_DIAMOND -> {
                Icon(
                    imageVector = resolveSafetySignIcon(sign.iconKey),
                    contentDescription = null,
                    tint = SafetyInk,
                    modifier = Modifier.size(iconSize)
                )
            }

            SafetySignShape.MANDATORY_CIRCLE, SafetySignShape.TRAFFIC_REG_CIRCLE -> {
                val badge = sign.badgeText
                if (badge == "↑" || badge == "→") {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = (26f * scale).sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = resolveSafetySignIcon(sign.iconKey),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
