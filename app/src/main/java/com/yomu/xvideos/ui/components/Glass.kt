package com.yomu.xvideos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yomu.xvideos.ui.theme.Accent
import com.yomu.xvideos.ui.theme.AccentBright
import com.yomu.xvideos.ui.theme.BackgroundBottom
import com.yomu.xvideos.ui.theme.BackgroundMid
import com.yomu.xvideos.ui.theme.BackgroundTop
import com.yomu.xvideos.ui.theme.GreenGlow

/**
 * Superficie de vidrio translúcido: sombra violeta suave, relleno con
 * degradado sutil y borde claro que simula el reflejo del cristal.
 */
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color = Color.White,
    topAlpha: Float = 0.12f,
    bottomAlpha: Float = 0.04f,
    borderAlpha: Float = 0.22f,
    elevation: Int = 16,
    borderColor: Color? = null,
): Modifier = this
    .shadow(
        elevation = elevation.dp,
        shape = shape,
        ambientColor = GreenGlow.copy(alpha = 0.35f),
        spotColor = GreenGlow.copy(alpha = 0.35f),
    )
    .clip(shape)
    .background(
        Brush.linearGradient(
            colors = listOf(
                tint.copy(alpha = topAlpha),
                tint.copy(alpha = bottomAlpha),
            )
        )
    )
    .border(
        width = if (borderColor != null) 1.5.dp else 1.dp,
        brush = if (borderColor != null) {
            Brush.linearGradient(
                colors = listOf(
                    borderColor,
                    borderColor.copy(alpha = 0.35f),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = borderAlpha),
                    Color.White.copy(alpha = 0.04f),
                )
            )
        },
        shape = shape,
    )

/** Fondo global con degradado violeta y un halo de luz superior. */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        colors = listOf(BackgroundTop, BackgroundMid, BackgroundBottom),
                        startY = 0f,
                        endY = size.height,
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(GreenGlow.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.width * 1.15f,
                    )
                )
            },
        content = content,
    )
}

/** Botón tipo píldora, relleno lavanda o translúcido. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (filled) {
                    Modifier.background(Brush.linearGradient(listOf(AccentBright, Accent)))
                } else {
                    Modifier.background(Color.White.copy(alpha = 0.08f))
                }
            )
            .then(
                if (filled) Modifier else Modifier.border(1.dp, Color.White.copy(alpha = 0.20f), shape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (filled) BackgroundBottom else Accent,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
