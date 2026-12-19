package dev.vanshu.sway.ui.profile

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.formatXp
import dev.vanshu.sway.data.levelProgress
import dev.vanshu.sway.data.resolveTitle
import dev.vanshu.sway.data.xpForLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Copies a picked image into app storage (downscaled JPEG). Returns the file path, or null on failure. */
suspend fun saveProfileImage(context: Context, uri: Uri, kind: String, maxPx: Int): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
            val bmp = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null
            val file = File(context.filesDir, "profile_${kind}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            file.path
        }.getOrNull()
    }

fun deleteProfileImage(path: String) {
    if (path.isNotBlank()) runCatching { File(path).delete() }
}

private fun fitPolygon(poly: RoundedPolygon, left: Float, top: Float, size: Float): Path {
    val unit = Path().also { poly.normalized().toPath(it) }
    val b = RectF().also { unit.computeBounds(it, true) }
    val scale = size / maxOf(b.width(), b.height()).coerceAtLeast(1e-4f)
    val m = Matrix()
    m.postTranslate(-b.centerX(), -b.centerY())
    m.postScale(scale, scale)
    m.postTranslate(left + size / 2f, top + size / 2f)
    return Path().also { unit.transform(m, it) }
}

class ShareColors(
    val surface: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val tertiaryContainer: Int,
    val card: Int,
)

/** Draws the profile card with plain Canvas calls (no composition needed) and returns a 1080x1500 bitmap. */
private fun renderShareCard(store: SwayStore, colors: ShareColors): Bitmap {
    val w = 1080
    val h = 1500
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    c.drawColor(colors.surface)

    val profile = store.profile
    val level = store.level

    // banner
    val bannerRect = RectF(40f, 40f, w - 40f, 400f)
    val bannerPath = Path().apply { addRoundRect(bannerRect, 64f, 64f, Path.Direction.CW) }
    c.save(); c.clipPath(bannerPath)
    val banner = profile.bannerPath.takeIf { it.isNotBlank() && File(it).exists() }?.let { BitmapFactory.decodeFile(it) }
    if (banner != null) {
        val s = maxOf(bannerRect.width() / banner.width, bannerRect.height() / banner.height)
        val m = Matrix().apply {
            postScale(s, s)
            postTranslate(bannerRect.centerX() - banner.width * s / 2f, bannerRect.centerY() - banner.height * s / 2f)
        }
        c.drawBitmap(banner, m, p)
    } else {
        p.shader = LinearGradient(0f, 0f, w.toFloat(), 400f, colors.primaryContainer, colors.tertiaryContainer, Shader.TileMode.CLAMP)
        c.drawRect(bannerRect, p); p.shader = null
    }
    c.restore()

    // avatar
    val aSize = 280f
    val aLeft = 80f
    val aTop = 270f
    val shapeDef = avatarShapeById(profile.shapeId, level)
    val border = borderById(profile.borderId)
    p.color = colors.surface
    c.drawPath(fitPolygon(shapeDef.polygon, aLeft - 14f, aTop - 14f, aSize + 28f), p)
    if (border != null) {
        p.color = border.colors.first().toArgb()
        c.drawPath(fitPolygon(shapeDef.polygon, aLeft - 8f, aTop - 8f, aSize + 16f), p)
        p.color = colors.surface
        c.drawPath(fitPolygon(shapeDef.polygon, aLeft - 2f, aTop - 2f, aSize + 4f), p)
    }
    val avatarPath = fitPolygon(shapeDef.polygon, aLeft, aTop, aSize)
    c.save(); c.clipPath(avatarPath)
    val avatar = profile.avatarPath.takeIf { it.isNotBlank() && File(it).exists() }?.let { BitmapFactory.decodeFile(it) }
    if (avatar != null) {
        val s = maxOf(aSize / avatar.width, aSize / avatar.height)
        val m = Matrix().apply {
            postScale(s, s)
            postTranslate(aLeft + aSize / 2f - avatar.width * s / 2f, aTop + aSize / 2f - avatar.height * s / 2f)
        }
        c.drawBitmap(avatar, m, p)
    } else {
        p.color = colors.primaryContainer
        c.drawRect(aLeft, aTop, aLeft + aSize, aTop + aSize, p)
        val t = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.primary; textSize = 120f; isFakeBoldText = true; textAlign = Paint.Align.CENTER
        }
        c.drawText(profile.displayName.take(1).uppercase(), aLeft + aSize / 2f, aTop + aSize / 2f + 42f, t)
    }
    c.restore()

    // name / title
    val name = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurface; textSize = 72f; isFakeBoldText = true }
    val sub = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.primary; textSize = 40f; isFakeBoldText = true }
    val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurfaceVariant; textSize = 38f }
    c.drawText(profile.displayName.take(22), 80f, 650f, name)
    c.drawText("${resolveTitle(profile.titleId, level).name} · Level $level", 80f, 706f, sub)
    var y = 740f
    if (profile.bio.isNotBlank()) {
        val sl = StaticLayout.Builder.obtain(profile.bio.take(140), 0, minOf(profile.bio.length, 140), body, w - 160)
            .setMaxLines(3).setEllipsize(android.text.TextUtils.TruncateAt.END)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        c.save(); c.translate(80f, y); sl.draw(c); c.restore()
        y += sl.height + 10f
    }

    // XP bar
    y += 30f
    p.color = colors.card
    c.drawRoundRect(80f, y, w - 80f, y + 34f, 17f, 17f, p)
    p.color = colors.primary
    c.drawRoundRect(80f, y, 80f + (w - 160f) * levelProgress(store.xpTotal), y + 34f, 17f, 17f, p)
    c.drawText("${formatXp(store.xpTotal)} XP · ${formatXp(xpForLevel(level + 1) - store.xpTotal)} to level ${level + 1}", 80f, y + 90f, body)
    y += 150f

    // stat tiles
    val tiles = listOf(
        "Tasks done" to store.stats.tasksCompleted.toString(),
        "Best streak" to "${store.stats.bestStreak}d",
        "Active days" to store.activeDays.toString(),
        "Notes" to store.stats.notesCreated.toString(),
    )
    val tw = (w - 160f - 3 * 24f) / 4f
    val big = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurface; textSize = 54f; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
    val small = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurfaceVariant; textSize = 28f; textAlign = Paint.Align.CENTER }
    tiles.forEachIndexed { i, (label, value) ->
        val x = 80f + i * (tw + 24f)
        p.color = colors.card
        c.drawRoundRect(x, y, x + tw, y + 170f, 36f, 36f, p)
        c.drawText(value, x + tw / 2f, y + 86f, big)
        c.drawText(label, x + tw / 2f, y + 136f, small)
    }
    y += 230f

    // top achievements
    c.drawText("Top achievements", 80f, y, sub)
    y += 30f
    val top = store.achievementStates().filter { it.tier > 0 }.sortedByDescending { it.tier * 1000 + it.fraction * 100 }.take(3)
    if (top.isEmpty()) {
        c.drawText("Just getting started", 80f, y + 60f, body)
    }
    top.forEachIndexed { i, a ->
        val top0 = y + 20f + i * 130f
        p.color = colors.card
        c.drawRoundRect(80f, top0, w - 80f, top0 + 110f, 40f, 40f, p)
        p.color = colors.primary
        c.drawCircle(150f, top0 + 55f, 34f, p)
        val tier = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onPrimary; textSize = 36f; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
        c.drawText(a.tier.toString(), 150f, top0 + 68f, tier)
        val t1 = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurface; textSize = 42f; isFakeBoldText = true }
        c.drawText(a.def.title, 210f, top0 + 50f, t1)
        c.drawText("${a.tierName} · ${a.current}", 210f, top0 + 92f, small.apply { textAlign = Paint.Align.LEFT })
    }

    val foot = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.onSurfaceVariant; textSize = 32f; textAlign = Paint.Align.CENTER }
    c.drawText("Sway · offline tasks, habits & notes", w / 2f, h - 50f, foot)
    return bmp
}

/** Renders the card, writes it to the cache and opens the system share sheet. */
suspend fun shareProfileCard(context: Context, store: SwayStore, colors: ShareColors) {
    val uri = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = renderShareCard(store, colors)
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "sway_profile.png")
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()
    } ?: return
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share profile").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    store.markShared()
}
