package com.example.analogclock

import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val UZ_DAYS = listOf(
    "Yakshanba", "Dushanba", "Seshanba", "Chorshanba",
    "Payshanba", "Juma", "Shanba"
)

private val UZ_MONTHS = listOf(
    "yanvar", "fevral", "mart", "aprel", "may", "iyun",
    "iyul", "avgust", "sentyabr", "oktyabr", "noyabr", "dekabr"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            GlassClockScreen()
        }
    }
}

@Composable
fun GlassClockScreen() {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(16L)
        }
    }

    val calendar = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }

    val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val hour12 = calendar.get(Calendar.HOUR)
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val millis = calendar.get(Calendar.MILLISECOND)

    val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val monthIndex = calendar.get(Calendar.MONTH).coerceIn(0, 11)
    val dateLabel = "${UZ_DAYS[dayIndex]} · ${calendar.get(Calendar.DAY_OF_MONTH)}-${UZ_MONTHS[monthIndex]}, ${calendar.get(Calendar.YEAR)}"
    val digitalTime = String.format(Locale.US, "%02d:%02d:%02d", hour24, minute, second)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117)),
        contentAlignment = Alignment.Center
    ) {
        // Oyna effektini ochib beruvchi fon nurlari
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x552E5B9A), Color(0x000D1117)),
                    center = Offset(size.width * 0.2f, size.height * 0.22f),
                    radius = size.maxDimension * 0.45f
                ),
                radius = size.maxDimension * 0.45f,
                center = Offset(size.width * 0.2f, size.height * 0.22f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x441B6A7A), Color(0x000D1117)),
                    center = Offset(size.width * 0.85f, size.height * 0.78f),
                    radius = size.maxDimension * 0.5f
                ),
                radius = size.maxDimension * 0.5f,
                center = Offset(size.width * 0.85f, size.height * 0.78f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GLASS CLOCK",
                color = Color(0x99EEF1F4),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            GlassAnalogClock(
                hour = hour12,
                minute = minute,
                second = second,
                millis = millis,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Oynasimon raqamli vaqt va sana kartochkasi
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0x26FFFFFF), Color(0x0DFFFFFF))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x55FFFFFF), Color(0x14FFFFFF))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = digitalTime,
                    color = Color(0xFFEEF1F4),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateLabel,
                    color = Color(0xA6EEF1F4),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun GlassAnalogClock(
    hour: Int,
    minute: Int,
    second: Int,
    millis: Int,
    modifier: Modifier = Modifier
) {
    val numberPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(230, 238, 241, 244)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }

    Canvas(modifier = modifier) {
        val radius = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Tashqi yumshoq soya
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x40000000), Color(0x00000000)),
                center = Offset(center.x, center.y + radius * 0.04f),
                radius = radius * 1.08f
            ),
            radius = radius * 1.08f,
            center = Offset(center.x, center.y + radius * 0.04f)
        )

        // Oynasimon sirt foni
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0x36FFFFFF), Color(0x14FFFFFF), Color(0x0BFFFFFF)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius * 0.94f,
            center = center
        )

        // Yuqori qismdagi yorug‘lik aksi
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x28FFFFFF), Color(0x00FFFFFF)),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.35f),
                radius = radius * 0.78f
            ),
            radius = radius * 0.93f,
            center = center
        )

        // Shisha chekka chizig‘i
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0x88FFFFFF), Color(0x1AFFFFFF), Color(0x44FFFFFF)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius * 0.94f,
            center = center,
            style = Stroke(width = radius * 0.015f)
        )

        // Ichki nozik halqa
        drawCircle(
            color = Color(0x1AFFFFFF),
            radius = radius * 0.89f,
            center = center,
            style = Stroke(width = radius * 0.006f)
        )

        // 60 ta daqiqa va soat belgilari
        for (i in 0 until 60) {
            val isHourTick = i % 5 == 0
            val angleRad = Math.toRadians(i * 6.0 - 90.0)
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()

            val outerR = radius * 0.855f
            val innerR = if (isHourTick) radius * 0.775f else radius * 0.82f

            drawLine(
                color = if (isHourTick) Color(0xE6EEF1F4) else Color(0x55EEF1F4),
                start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                end = Offset(center.x + cosA * outerR, center.y + sinA * outerR),
                strokeWidth = if (isHourTick) radius * 0.022f else radius * 0.009f,
                cap = StrokeCap.Round
            )
        }

        // 1..12 raqamlari
        numberPaint.textSize = radius * 0.14f
        val textVerticalOffset = (numberPaint.descent() + numberPaint.ascent()) / 2f
        val numberRadius = radius * 0.655f
        for (n in 1..12) {
            val angleRad = Math.toRadians(n * 30.0 - 90.0)
            val x = center.x + cos(angleRad).toFloat() * numberRadius
            val y = center.y + sin(angleRad).toFloat() * numberRadius - textVerticalOffset
            drawContext.canvas.nativeCanvas.drawText(n.toString(), x, y, numberPaint)
        }

        // Silliq aylanish burchaklari
        val smoothSecond = second + millis / 1000f
        val smoothMinute = minute + smoothSecond / 60f
        val smoothHour = hour + smoothMinute / 60f

        val hourAngle = smoothHour * 30f - 90f
        val minuteAngle = smoothMinute * 6f - 90f
        val secondAngle = smoothSecond * 6f - 90f

        drawClockHand(
            center = center,
            angleDeg = hourAngle,
            length = radius * 0.48f,
            tailLength = radius * 0.10f,
            strokeWidth = radius * 0.046f,
            color = Color(0xF0FFFFFF),
            shadowOffset = radius * 0.014f
        )

        drawClockHand(
            center = center,
            angleDeg = minuteAngle,
            length = radius * 0.68f,
            tailLength = radius * 0.13f,
            strokeWidth = radius * 0.032f,
            color = Color(0xE0EEF1F4),
            shadowOffset = radius * 0.014f
        )

        drawClockHand(
            center = center,
            angleDeg = secondAngle,
            length = radius * 0.76f,
            tailLength = radius * 0.18f,
            strokeWidth = radius * 0.013f,
            color = Color(0xFF7DD3FC),
            shadowOffset = radius * 0.01f
        )

        // Markaziy nuqta qatlamlari
        drawCircle(color = Color(0xFF161B22), radius = radius * 0.055f, center = center)
        drawCircle(color = Color(0xFF7DD3FC), radius = radius * 0.034f, center = center)
        drawCircle(color = Color(0xFFEEF1F4), radius = radius * 0.016f, center = center)
    }
}

private fun DrawScope.drawClockHand(
    center: Offset,
    angleDeg: Float,
    length: Float,
    tailLength: Float,
    strokeWidth: Float,
    color: Color,
    shadowOffset: Float
) {
    val angleRad = Math.toRadians(angleDeg.toDouble())
    val cosA = cos(angleRad).toFloat()
    val sinA = sin(angleRad).toFloat()

    val start = Offset(center.x - cosA * tailLength, center.y - sinA * tailLength)
    val end = Offset(center.x + cosA * length, center.y + sinA * length)

    drawLine(
        color = Color(0x40000000),
        start = Offset(start.x, start.y + shadowOffset),
        end = Offset(end.x, end.y + shadowOffset),
        strokeWidth = strokeWidth * 1.1f,
        cap = StrokeCap.Round
    )

    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}
