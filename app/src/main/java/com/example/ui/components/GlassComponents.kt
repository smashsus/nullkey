package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderOuter
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.GlassOrbMint
import com.example.ui.theme.GlassOrbSky
import com.example.ui.theme.PearlWhiteBg
import com.example.ui.theme.PureWhite

@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PureWhite,
                        PearlWhiteBg,
                        Color(0xFFEEF4FB)
                    )
                )
            )
            .drawBehind {
                // Soft luminous ambient orbs behind frosted white glass cards
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlassOrbSky, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlassOrbMint, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.62f),
                        radius = size.width * 0.7f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.62f),
                    radius = size.width * 0.7f
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderColor: Color = GlassBorderOuter,
    tintColor: Color = PureWhite.copy(alpha = 0.82f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = Color(0x140F172A),
                spotColor = Color(0x140F172A)
            )
            .border(width = 1.dp, color = GlassBorderSpecular, shape = shape),
        shape = shape,
        color = tintColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.75f))
    ) {
        Column(content = content)
    }
}
