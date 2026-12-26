package com.flux.files.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.*
import androidx.graphics.shapes.RoundedPolygon
import com.flux.files.data.FileRepo

// Original two-tone illustrations. Every mark uses the same 48-unit drawing grid.
private val silhouettes = mapOf(
    "Camera" to "M10 12 H14 L17 7 Q18 6 20 6 H28 Q30 6 31 7 L34 12 H38 Q45 12 45 19 V34 Q45 41 38 41 H10 Q3 41 3 34 V19 Q3 12 10 12 Z",
    "Downloads" to "M19 6 Q19 3 22 3 H26 Q29 3 29 6 V19 H36 Q39 19 37 22 L26 33 Q24 35 22 33 L11 22 Q9 19 12 19 H19 Z",
    "Images" to "M5 35 L14 22 Q16 19 19 22 L25 29 L30 24 Q32 22 34 24 L43 35 V36 Q43 43 36 43 H12 Q5 43 5 36Z",
    "Videos" to "M19 14 Q16 12 16 16 V32 Q16 36 19 34 L34 26 Q37 24 34 22 Z",
    "Docs" to "M14 3 H28 L40 15 V39 Q40 45 34 45 H14 Q8 45 8 39 V9 Q8 3 14 3Z",
    "Movies" to "M6 16 L4 10 Q3 6 8 5 L37 1 Q41 1 42 5 L43 10 Z",
    "APKs" to "M4 27 Q5 10 24 10 Q43 10 44 27 Z",
)
private val shapes = silhouettes.mapValues { PathParser().parsePathString(it.value).toPath() }

@Composable
internal fun FileArtwork(name: String, polygon: RoundedPolygon, accent: Color,
    pressed: Boolean, size: Dp, modifier: Modifier = Modifier) {
    val shape = rememberBadgeShape(polygon, pressed)
    val spin by animateFloatAsState(if (pressed && FileRepo.m3ePress) 18f else 0f,
        spring(.64f, 550f), label = "File badge")
    val dark = lerp(accent, Color.Black, .79f)
    val mid = lerp(accent, dark, .47f)
    val light = lerp(accent, Color.White, .76f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().graphicsLayer { rotationZ = spin }.clip(shape).background(accent))
        Canvas(Modifier.fillMaxSize(.61f)) {
            val k = this.size.minDimension / 48f
            scale(k, Offset.Zero) {
                fun rect(x: Float, y: Float, w: Float, h: Float, radius: Float, c: Color) =
                    drawRoundRect(c, Offset(x,y), Size(w,h), CornerRadius(radius))
                fun line(x: Float,y: Float,u: Float,v: Float,c: Color,w: Float = 4f) =
                    drawLine(c, Offset(x,y), Offset(u,v), w, StrokeCap.Round)
                fun mark(key: String, c: Color) = drawPath(shapes.getValue(key), c)
                when(name) {
                    "Camera", "Photos" -> {
                        mark("Camera",dark)
                        drawCircle(accent,11f,Offset(24f,26f))
                        drawCircle(mid,7f,Offset(24f,26f))
                        drawCircle(light,2.8f,Offset(26f,23f))
                        drawCircle(light,2f,Offset(37f,17f))
                    }
                    "Downloads" -> {
                        rect(3f,28f,42f,16f,6f,mid)
                        rect(10f,26f,28f,11f,4f,accent)
                        mark(name,dark)
                        drawCircle(light,2f,Offset(38f,36f))
                    }
                    "Screenshots" -> {
                        rect(11f,5f,26f,38f,6f,mid)
                        rect(15f,10f,18f,25f,3f,light)
                        for (i in 0..3) rotate(90f*i,Offset(24f,24f)) {
                            line(4f,14f,4f,6f,dark); line(4f,6f,12f,6f,dark)
                        }
                        drawCircle(dark,2f,Offset(24f,39f))
                    }
                    "Movies" -> {
                        rect(5f,15f,38f,28f,6f,dark)
                        mark(name,mid)
                        for(i in 0..2) line(10f+i*10,7f-i*1.4f,14f+i*10,11f-i*1.4f,light,3f)
                        translate(0f,5f) { scale(.68f,Offset(24f,24f)) { mark("Videos",accent) } }
                    }
                    "Images" -> {
                        rect(5f,5f,38f,38f,8f,mid)
                        drawCircle(light,5f,Offset(31f,15f))
                        mark(name,dark)
                    }
                    "Videos" -> {
                        rect(9f,4f,30f,12f,5f,mid)
                        rect(2f,10f,44f,33f,9f,dark)
                        translate(1f,2f) { mark(name,light) }
                    }
                    "Audio" -> {
                        listOf(13,26,40,20,31).forEachIndexed { i,h ->
                            line(6f+i*9,24f-h/2f,6f+i*9,24f+h/2f,if(i%2==0)dark else mid,6f)
                        }
                    }
                    "Archives" -> {
                        rect(6f,9f,36f,35f,6f,dark)
                        rect(3f,4f,42f,10f,4f,mid)
                        repeat(5) { rect(if(it%2==0)19f else 24f,6f+it*4,5f,4f,1f,light) }
                        rect(19f,27f,10f,12f,3f,accent)
                        rect(22f,33f,4f,3f,1f,dark)
                    }
                    "APKs" -> {
                        line(15f,14f,10f,6f,dark,3f); line(33f,14f,38f,6f,dark,3f)
                        mark(name,dark)
                        for(x in listOf(15f,33f)) drawCircle(light,2.4f,Offset(x,20f))
                        rect(4f,30f,40f,12f,6f,mid)
                        line(19f,36f,29f,36f,light,3f)
                    }
                    else -> {
                        mark("Docs",dark)
                        rect(27f,4f,13f,12f,3f,mid)
                        line(15f,23f,33f,23f,light)
                        line(15f,31f,26f,31f,accent)
                        if(name=="Documents") drawCircle(light,4f,Offset(17f,13f))
                    }
                }
            }
        }
    }
}
