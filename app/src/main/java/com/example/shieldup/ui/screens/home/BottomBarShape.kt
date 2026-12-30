package com.example.shieldup.ui.screens.home

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class BottomBarShape : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val scaleX = size.width / 412f
        val scaleY = size.height / 117f

        fun sx(x: Float) = x * scaleX
        fun sy(y: Float) = y * scaleY

        return Outline.Generic(
            Path().apply {

                moveTo(sx(120.5f), sy(0.7f))

                lineTo(sx(0f), sy(0.7f))
                lineTo(sx(0f), sy(117f))
                lineTo(sx(412f), sy(117f))
                lineTo(sx(412f), sy(0.7f))

                cubicTo(
                    sx(412f), sy(0.7f),
                    sx(344.79f), sy(0f),
                    sx(283.25f), sy(0f)
                )

                cubicTo(
                    sx(253.59f), sy(0f),
                    sx(234.57f), sy(50.44f),
                    sx(206f), sy(50.44f)
                )

                cubicTo(
                    sx(177.43f), sy(50.44f),
                    sx(151.81f), sy(0.7f),
                    sx(120.5f), sy(0.7f)
                )

                close()
            }
        )
    }
}