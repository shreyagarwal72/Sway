package dev.vanshu.sway.ui.profile

import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Loads (and downsamples) an image file off the main thread. */
@Composable
fun rememberFileBitmap(path: String, maxPx: Int = 512): State<ImageBitmap?> =
    produceState<ImageBitmap?>(initialValue = null, path, maxPx) {
        value = if (path.isBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                if (!File(path).exists()) return@runCatching null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
            }.getOrNull()
        }
    }

private class RotatingSweep(private val colors: List<Color>, private val degrees: Float) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val closed = colors + colors.first()
        val shader = SweepGradient(cx, cy, closed.map { it.toArgb() }.toIntArray(), null)
        shader.setLocalMatrix(Matrix().apply { postRotate(degrees, cx, cy) })
        return shader
    }
}

/** Avatar with an optional animated level border. */
@Composable
fun ProfileAvatar(
    imagePath: String,
    initial: String,
    shape: Shape,
    border: AvatarBorder?,
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val stroke = if (border != null) size * 0.045f else 0.dp
    val effect = if (border == null || !animate) BorderEffect.NONE else border.effect
    val transition = rememberInfiniteTransition(label = "avatarRing")
    val spin by transition.animateFloat(
        0f, 360f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "spin",
    )
    val pulse by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "pulse",
    )
    val bitmap by rememberFileBitmap(imagePath, 512)

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                if (border == null) return@drawBehind
                val base = if (border.colors.size == 1) SolidColor(border.colors[0]) else {
                    if (effect == BorderEffect.SPIN) RotatingSweep(border.colors, spin)
                    else Brush.sweepGradient(border.colors + border.colors.first())
                }
                val w = stroke.toPx() * (if (effect == BorderEffect.PULSE) 0.8f + 0.5f * pulse else 1f)
                val outline = shape.createOutline(Size(this.size.width - w, this.size.height - w), layoutDirection, this)
                translate(w / 2f, w / 2f) {
                    drawOutline(outline, base, style = Stroke(w))
                    if (effect == BorderEffect.SHINE) {
                        val shine = RotatingSweep(
                            listOf(Color.Transparent, Color.Transparent, Color.White.copy(alpha = 0.85f), Color.Transparent, Color.Transparent),
                            spin,
                        )
                        drawOutline(outline, shine, style = Stroke(w))
                    }
                }
            }
            .padding(stroke * 1.6f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(bmp, contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(
                    text = initial.take(1).uppercase().ifBlank { "S" },
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.4f).sp,
                )
            }
        }
    }
}

