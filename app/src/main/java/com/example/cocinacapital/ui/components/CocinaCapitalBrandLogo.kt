package com.example.cocinacapital.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.ui.theme.AzulOscuro
import com.example.cocinacapital.ui.theme.AzulPrimario
import com.example.cocinacapital.ui.theme.BlancoPuro

@Composable
fun CocinaCapitalBrandLogo(
    modifier: Modifier = Modifier,
    logoSize: Dp = 64.dp,
    showText: Boolean = true,
    textColor: Color = AzulPrimario,
    isDarkBackground: Boolean = false
) {
    val brandTeal = if (isDarkBackground) BlancoPuro else AzulPrimario
    val innerCircleColor = if (isDarkBackground) AzulPrimario else BlancoPuro
    val forkColor = if (isDarkBackground) BlancoPuro else AzulPrimario
    val ticketBg = Color(0xFFA2E0EA)
    val percentColor = AzulOscuro

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(logoSize, logoSize * 1.15f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Pin teardrop path
                val pinPath = Path().apply {
                    val radius = w * 0.42f
                    val centerX = w * 0.46f
                    val centerY = h * 0.4f

                    moveTo(centerX, h * 0.88f)
                    cubicTo(
                        centerX - radius * 0.8f, h * 0.72f,
                        centerX - radius, centerY + radius * 0.8f,
                        centerX - radius, centerY
                    )
                    cubicTo(
                        centerX - radius, centerY - radius,
                        centerX + radius, centerY - radius,
                        centerX + radius, centerY
                    )
                    cubicTo(
                        centerX + radius, centerY + radius * 0.8f,
                        centerX + radius * 0.8f, h * 0.72f,
                        centerX, h * 0.88f
                    )
                    close()
                }

                drawPath(path = pinPath, color = brandTeal)

                // Inner white circle
                val innerCenterX = w * 0.46f
                val innerCenterY = h * 0.4f
                val innerRadius = w * 0.23f
                drawCircle(
                    color = innerCircleColor,
                    radius = innerRadius,
                    center = Offset(innerCenterX, innerCenterY)
                )

                // Fork Symbol in center of inner circle
                val forkW = innerRadius * 0.8f
                val forkH = innerRadius * 1.2f
                val forkX = innerCenterX - forkW / 2
                val forkY = innerCenterY - forkH / 2

                // Left tine
                drawRect(
                    color = forkColor,
                    topLeft = Offset(forkX, forkY),
                    size = Size(forkW * 0.2f, forkH * 0.45f)
                )
                // Center tine
                drawRect(
                    color = forkColor,
                    topLeft = Offset(forkX + forkW * 0.4f, forkY),
                    size = Size(forkW * 0.2f, forkH * 0.45f)
                )
                // Right tine
                drawRect(
                    color = forkColor,
                    topLeft = Offset(forkX + forkW * 0.8f, forkY),
                    size = Size(forkW * 0.2f, forkH * 0.45f)
                )
                // Base bridge
                drawRect(
                    color = forkColor,
                    topLeft = Offset(forkX, forkY + forkH * 0.38f),
                    size = Size(forkW, forkH * 0.15f)
                )
                // Stem
                drawRect(
                    color = forkColor,
                    topLeft = Offset(forkX + forkW * 0.38f, forkY + forkH * 0.5f),
                    size = Size(forkW * 0.24f, forkH * 0.5f)
                )
            }

            // Ticket % Coupon Badge attached on bottom right
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = ticketBg,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%",
                        fontSize = (logoSize.value * 0.22f).sp,
                        fontWeight = FontWeight.Black,
                        color = percentColor
                    )
                }
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "Cocina",
                    fontWeight = FontWeight.Black,
                    fontSize = (logoSize.value * 0.38f).sp,
                    color = brandTeal,
                    lineHeight = (logoSize.value * 0.4f).sp
                )
                Text(
                    text = "Capital",
                    fontWeight = FontWeight.Black,
                    fontSize = (logoSize.value * 0.38f).sp,
                    color = brandTeal,
                    lineHeight = (logoSize.value * 0.4f).sp
                )
            }
        }
    }
}
