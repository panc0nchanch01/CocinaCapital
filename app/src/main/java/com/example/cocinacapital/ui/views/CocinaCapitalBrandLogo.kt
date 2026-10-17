package com.example.cocinacapital.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    logoSize: Dp = 48.dp,
    textColor: Color = AzulOscuro,
    showText: Boolean = true,
    darkTheme: Boolean = false
) {
    val iconBgColor = if (darkTheme) BlancoPuro else AzulPrimario
    val iconColor = if (darkTheme) AzulPrimario else BlancoPuro
    val labelColor = if (darkTheme) BlancoPuro else textColor

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Pin Isotipo de Ubicación con Tenedor/Restaurante
        Surface(
            shape = CircleShape,
            color = iconBgColor,
            shadowElevation = 3.dp,
            modifier = Modifier.size(logoSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = "Cocina Capital Logo",
                    tint = iconColor,
                    modifier = Modifier.size(logoSize * 0.55f)
                )
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Cocina",
                    fontWeight = FontWeight.Black,
                    fontSize = (logoSize.value * 0.45f).sp,
                    color = labelColor,
                    lineHeight = (logoSize.value * 0.45f).sp
                )
                Text(
                    text = "Capital",
                    fontWeight = FontWeight.Black,
                    fontSize = (logoSize.value * 0.45f).sp,
                    color = labelColor,
                    lineHeight = (logoSize.value * 0.45f).sp
                )
            }
        }
    }
}
