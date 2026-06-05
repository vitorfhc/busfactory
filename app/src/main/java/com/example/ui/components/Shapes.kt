package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun WindowShape(type: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val windowColor = Color(0xFF87CEEB)
        when (type) {
            "Round" -> drawCircle(windowColor)
            "Wide" -> drawRoundRect(
                color = windowColor,
                size = Size(size.width, size.height * 0.6f),
                topLeft = Offset(0f, size.height * 0.2f),
                cornerRadius = CornerRadius(16f, 16f)
            )
            else -> drawRoundRect(
                color = windowColor,
                cornerRadius = CornerRadius(24f, 24f)
            )
        }
    }
}

@Composable
fun WheelShape(type: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2
        val cy = size.height / 2
        val radius = size.width / 2
        when (type) {
            "Sport" -> {
                drawCircle(Color.Black, radius = radius, center = Offset(cx, cy))
                drawCircle(Color.LightGray, radius = radius * 0.7f, center = Offset(cx, cy))
                drawCircle(Color.DarkGray, radius = radius * 0.3f, center = Offset(cx, cy))
            }
            "Offroad" -> {
                drawCircle(Color(0xFF333333), radius = radius * 1.1f, center = Offset(cx, cy))
                drawCircle(Color.Black, radius = radius, center = Offset(cx, cy))
                drawCircle(Color.Gray, radius = radius * 0.5f, center = Offset(cx, cy))
                drawCircle(Color.Black, radius = radius * 0.2f, center = Offset(cx, cy))
            }
            else -> {
                drawCircle(Color.Black, radius = radius, center = Offset(cx, cy))
                drawCircle(Color.White, radius = radius * 0.4f, center = Offset(cx, cy))
            }
        }
    }
}

@Composable
fun BusCanvas(
    color: Color,
    windowType: String,
    wheelType: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        val bodyHeight = h * 0.7f
        val bodyY = h * 0.1f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.05f, bodyY),
            size = Size(w * 0.9f, bodyHeight),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        
        val windowColor = Color(0xFF87CEEB)
        val windowCount = 4
        val windowWidth = w * 0.15f
        val windowHeight = h * 0.25f
        val startX = w * 0.1f
        val space = (w * 0.8f - (windowWidth * windowCount)) / (windowCount + 1)
        
        for (i in 0 until windowCount) {
            val wx = startX + space * (i + 1) + windowWidth * i
            val wy = bodyY + h * 0.1f
            when (windowType) {
                "Round" -> drawCircle(
                    color = windowColor,
                    radius = windowWidth / 2,
                    center = Offset(wx + windowWidth / 2, wy + windowHeight / 2)
                )
                "Wide" -> drawRoundRect(
                    color = windowColor,
                    topLeft = Offset(wx - w * 0.02f, wy),
                    size = Size(windowWidth + w * 0.04f, windowHeight),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                else -> drawRoundRect(
                    color = windowColor,
                    topLeft = Offset(wx, wy),
                    size = Size(windowWidth, windowHeight),
                    cornerRadius = CornerRadius(16f, 16f)
                )
            }
        }
        
        val wheelY = bodyY + bodyHeight - w * 0.02f
        val wheelRadius = w * 0.1f
        
        fun drawSingleWheel(wx: Float) {
            when (wheelType) {
                "Sport" -> {
                    drawCircle(Color.Black, radius = wheelRadius, center = Offset(wx, wheelY))
                    drawCircle(Color.LightGray, radius = wheelRadius * 0.7f, center = Offset(wx, wheelY))
                    drawCircle(Color.DarkGray, radius = wheelRadius * 0.3f, center = Offset(wx, wheelY))
                }
                "Offroad" -> {
                    drawCircle(Color(0xFF333333), radius = wheelRadius * 1.1f, center = Offset(wx, wheelY))
                    drawCircle(Color.Black, radius = wheelRadius, center = Offset(wx, wheelY))
                    drawCircle(Color.Gray, radius = wheelRadius * 0.5f, center = Offset(wx, wheelY))
                    drawCircle(Color.Black, radius = wheelRadius * 0.2f, center = Offset(wx, wheelY))
                }
                else -> {
                    drawCircle(Color.Black, radius = wheelRadius, center = Offset(wx, wheelY))
                    drawCircle(Color.White, radius = wheelRadius * 0.4f, center = Offset(wx, wheelY))
                }
            }
        }
        
        drawSingleWheel(w * 0.25f)
        drawSingleWheel(w * 0.75f)
    }
}
