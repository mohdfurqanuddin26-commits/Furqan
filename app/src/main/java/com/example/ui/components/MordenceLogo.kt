package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary

/**
 * Simple geometric "M" logo drawn in code via Jetpack Compose Canvas.
 * Matches the Mordence AI brand palette (deep obsidian, crisp white, electric cyan).
 */
@Composable
fun MordenceLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showBadgeBackground: Boolean = true
) {
    val description = stringResource(R.string.cd_mordence_logo)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        val w = this.size.width
        val h = this.size.height

        if (showBadgeBackground) {
            val radius = w * 0.28f
            // Subtle ambient glow behind the badge
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(CyanPrimary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.58f
                ),
                size = Size(w, h),
                cornerRadius = CornerRadius(radius, radius)
            )
            // Rounded obsidian badge
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(ObsidianElevated, ObsidianSurface),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                size = Size(w, h),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawRoundRect(
                color = ObsidianOutline,
                size = Size(w, h),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = w * 0.03f)
            )
        }

        val padX = if (showBadgeBackground) w * 0.24f else w * 0.08f
        val padTop = if (showBadgeBackground) h * 0.27f else h * 0.14f
        val padBottom = if (showBadgeBackground) h * 0.25f else h * 0.12f
        val strokeWidth = (if (showBadgeBackground) w * 0.095f else w * 0.135f)

        val leftX = padX
        val rightX = w - padX
        val midX = w * 0.5f
        val topY = padTop
        val botY = h - padBottom
        val innerMidY = topY + (botY - topY) * 0.52f

        // Back interlocking cyan ribbon (upper inner V + pillars)
        val cyanRibbon = Path().apply {
            moveTo(leftX + strokeWidth * 0.15f, botY)
            lineTo(leftX + strokeWidth * 0.15f, topY)
            lineTo(midX, innerMidY - strokeWidth * 0.72f)
            lineTo(rightX - strokeWidth * 0.15f, topY)
            lineTo(rightX - strokeWidth * 0.15f, botY)
        }
        drawPath(
            path = cyanRibbon,
            brush = Brush.linearGradient(
                colors = listOf(CyanBright, CyanPrimary),
                start = Offset(leftX, topY),
                end = Offset(rightX, botY)
            ),
            style = Stroke(
                width = strokeWidth * 0.78f,
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter
            )
        )

        // Primary crisp white geometric "M"
        val primaryM = Path().apply {
            moveTo(leftX, botY)
            lineTo(leftX, topY)
            lineTo(midX, innerMidY + strokeWidth * 0.25f)
            lineTo(rightX, topY)
            lineTo(rightX, botY)
        }
        drawPath(
            path = primaryM,
            color = TextPrimary,
            style = Stroke(
                width = strokeWidth * 0.72f,
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter
            )
        )
    }
}
