/*
 * ImageToolbox is an image editor for android
 * Copyright (c) 2026 T8RIN (Malik Mukhametzyanov)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * You should have received a copy of the Apache License
 * along with this program.  If not, see <http://www.apache.org/licenses/LICENSE-2.0>.
 */

package com.t8rin.imagetoolbox.feature.filters.data.model

import android.graphics.Bitmap
import android.graphics.Color
import android.util.LruCache
import androidx.core.graphics.createBitmap
import com.t8rin.imagetoolbox.core.domain.model.ImageModel
import com.t8rin.imagetoolbox.core.domain.model.IntegerSize
import com.t8rin.imagetoolbox.core.filters.domain.model.Filter
import com.t8rin.imagetoolbox.core.filters.domain.model.Filter.Displacement.Value
import com.t8rin.imagetoolbox.core.filters.domain.model.FilterInfo
import com.t8rin.imagetoolbox.core.filters.domain.model.enums.DisplacementBoundary
import com.t8rin.imagetoolbox.core.filters.domain.model.enums.DisplacementInterpolation
import com.t8rin.imagetoolbox.core.ksp.annotations.FilterDefinition
import com.t8rin.imagetoolbox.core.ksp.annotations.FilterGroups
import com.t8rin.imagetoolbox.core.resources.R
import com.t8rin.imagetoolbox.feature.filters.data.transformation.FilterTransformation
import com.t8rin.imagetoolbox.feature.filters.data.utils.image.loadBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.floor
import kotlin.math.roundToInt

@FilterDefinition(group = FilterGroups.DISTORTION)
internal class DisplacementFilter(
    override val value: Value
) : FilterTransformation, Filter.Displacement {

    override suspend fun transform(
        input: Bitmap,
        size: IntegerSize
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = input.width
        val height = input.height
        if (width <= 0 || height <= 0) return@withContext input

        val requestedSize = maxOf(width, height)
        val horizontalMap = DisplacementMapCache.load(value.horizontalMap, requestedSize)
            ?: return@withContext input
        val verticalMap = value.verticalMap?.let {
            DisplacementMapCache.load(it, requestedSize) ?: return@withContext input
        } ?: horizontalMap

        val srcPixels = IntArray(width * height)
        input.getPixels(srcPixels, 0, width, 0, 0, width, height)

        val hW = horizontalMap.width.coerceAtLeast(1)
        val hH = horizontalMap.height.coerceAtLeast(1)
        val hPixels = IntArray(hW * hH).also {
            horizontalMap.getPixels(it, 0, hW, 0, 0, hW, hH)
        }

        val vW = verticalMap.width.coerceAtLeast(1)
        val vH = verticalMap.height.coerceAtLeast(1)
        val vPixels = if (verticalMap === horizontalMap) {
            hPixels
        } else {
            IntArray(vW * vH).also { verticalMap.getPixels(it, 0, vW, 0, 0, vW, vH) }
        }

        val scaleX = value.strengthX * width * 0.5f
        val scaleY = value.strengthY * height * 0.5f
        val dstPixels = IntArray(width * height)

        for (y in 0 until height) {
            coroutineContext.ensureActive()
            val hRow = ((y.toLong() * hH) / height).toInt().coerceIn(0, hH - 1) * hW
            val vRow = ((y.toLong() * vH) / height).toInt().coerceIn(0, vH - 1) * vW
            val outRow = y * width
            for (x in 0 until width) {
                val hx = ((x.toLong() * hW) / width).toInt().coerceIn(0, hW - 1)
                val vx = ((x.toLong() * vW) / width).toInt().coerceIn(0, vW - 1)
                val dx = normalizedLuminance(hPixels[hRow + hx]) * scaleX
                val dy = normalizedLuminance(vPixels[vRow + vx]) * scaleY
                dstPixels[outRow + x] = samplePixel(
                    src = srcPixels,
                    width = width,
                    height = height,
                    fx = x + dx,
                    fy = y + dy,
                    interpolation = value.interpolation,
                    boundary = value.boundary
                )
            }
        }

        createBitmap(width, height).apply {
            setPixels(dstPixels, 0, width, 0, 0, width, height)
        }
    }

    companion object : Filter.Schema.Structured<Value> {
        override val info = FilterInfo(R.string.displacement, R.string.filter_help_displacement)

        override val parameters = structuredParameters {
            Value::horizontalMap.image(R.string.horizontal_displacement_map) { ImageModel("") }
            Value::verticalMap.editor(control(R.string.vertical_displacement_map, 0f..0f)) { null }
            Value::strengthX.float(R.string.displacement_strength_x, 0.1f, -1f..1f, roundTo = 3)
            Value::strengthY.float(R.string.displacement_strength_y, 0.1f, -1f..1f, roundTo = 3)
            Value::interpolation.enum(
                R.string.gmic_param_interpolation,
                label = {
                    when (it) {
                        DisplacementInterpolation.Nearest -> R.string.nearest
                        DisplacementInterpolation.Linear -> R.string.linear
                        DisplacementInterpolation.Cubic -> R.string.cubic
                    }
                }
            ) { DisplacementInterpolation.Linear }
            Value::boundary.enum(
                R.string.gmic_param_boundary,
                label = {
                    when (it) {
                        DisplacementBoundary.Transparent -> R.string.displacement_boundary_transparent
                        DisplacementBoundary.Clamp -> R.string.tile_mode_clamp
                        DisplacementBoundary.Wrap -> R.string.wrap
                        DisplacementBoundary.Mirror -> R.string.tile_mode_mirror
                    }
                }
            ) { DisplacementBoundary.Clamp }
        }
    }
}

private object DisplacementMapCache {
    private val cache = object : LruCache<String, Bitmap>(32 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }
    private val mutex = Mutex()

    suspend fun load(model: ImageModel, requestedSize: Int): Bitmap? = mutex.withLock {
        val key = "${model.data}@$requestedSize"
        cache.get(key)?.takeUnless(Bitmap::isRecycled)?.let { return it }

        val bitmap = try {
            model.data.loadBitmap(requestedSize)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Throwable) {
            null
        } ?: return null

        cache.put(key, bitmap)
        bitmap
    }
}

private fun normalizedLuminance(color: Int): Float {
    val luma = (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) / 255f
    return (luma - 0.5f) * 2f
}

private fun resolveIndex(coord: Int, size: Int, boundary: DisplacementBoundary): Int {
    if (coord in 0 until size) return coord
    return when (boundary) {
        DisplacementBoundary.Transparent -> -1
        DisplacementBoundary.Clamp -> coord.coerceIn(0, size - 1)
        DisplacementBoundary.Wrap -> ((coord % size) + size) % size
        DisplacementBoundary.Mirror -> {
            if (size == 1) return 0
            val period = size * 2 - 2
            val mod = ((coord % period) + period) % period
            if (mod < size) mod else period - mod
        }
    }
}

private fun pixelAt(
    src: IntArray,
    width: Int,
    height: Int,
    x: Int,
    y: Int,
    boundary: DisplacementBoundary
): Int {
    val rx = resolveIndex(x, width, boundary)
    val ry = resolveIndex(y, height, boundary)
    if (rx < 0 || ry < 0) return Color.TRANSPARENT
    return src[ry * width + rx]
}

private fun samplePixel(
    src: IntArray,
    width: Int,
    height: Int,
    fx: Float,
    fy: Float,
    interpolation: DisplacementInterpolation,
    boundary: DisplacementBoundary
): Int {
    return when (interpolation) {
        DisplacementInterpolation.Nearest -> pixelAt(
            src,
            width,
            height,
            fx.roundToInt(),
            fy.roundToInt(),
            boundary
        )

        DisplacementInterpolation.Linear -> {
            val x0 = floor(fx).toInt()
            val y0 = floor(fy).toInt()
            val tx = fx - x0
            val ty = fy - y0
            val c00 = pixelAt(src, width, height, x0, y0, boundary)
            val c10 = pixelAt(src, width, height, x0 + 1, y0, boundary)
            val c01 = pixelAt(src, width, height, x0, y0 + 1, boundary)
            val c11 = pixelAt(src, width, height, x0 + 1, y0 + 1, boundary)
            bilerpColor(c00, c10, c01, c11, tx, ty)
        }

        DisplacementInterpolation.Cubic -> {
            val x0 = floor(fx).toInt()
            val y0 = floor(fy).toInt()
            val tx = fx - x0
            val ty = fy - y0
            var a = 0f
            var r = 0f
            var g = 0f
            var b = 0f
            for (j in -1..2) {
                val wy = catmullRom(j - ty)
                var ra = 0f
                var rr = 0f
                var rg = 0f
                var rb = 0f
                for (i in -1..2) {
                    val wx = catmullRom(i - tx)
                    val c = pixelAt(src, width, height, x0 + i, y0 + j, boundary)
                    ra += Color.alpha(c) * wx
                    rr += Color.red(c) * wx
                    rg += Color.green(c) * wx
                    rb += Color.blue(c) * wx
                }
                a += ra * wy
                r += rr * wy
                g += rg * wy
                b += rb * wy
            }
            Color.argb(
                a.roundToInt().coerceIn(0, 255),
                r.roundToInt().coerceIn(0, 255),
                g.roundToInt().coerceIn(0, 255),
                b.roundToInt().coerceIn(0, 255)
            )
        }
    }
}

private fun catmullRom(t: Float): Float {
    val x = kotlin.math.abs(t)
    return when {
        x <= 1f -> (1.5f * x - 2.5f) * x * x + 1f
        x < 2f -> ((-0.5f * x + 2.5f) * x - 4f) * x + 2f
        else -> 0f
    }
}

private fun bilerpColor(c00: Int, c10: Int, c01: Int, c11: Int, tx: Float, ty: Float): Int {
    val itx = 1f - tx
    val ity = 1f - ty
    val w00 = itx * ity
    val w10 = tx * ity
    val w01 = itx * ty
    val w11 = tx * ty
    val a = (Color.alpha(c00) * w00 + Color.alpha(c10) * w10 + Color.alpha(c01) * w01 + Color.alpha(c11) * w11).roundToInt().coerceIn(0, 255)
    val r = (Color.red(c00) * w00 + Color.red(c10) * w10 + Color.red(c01) * w01 + Color.red(c11) * w11).roundToInt().coerceIn(0, 255)
    val g = (Color.green(c00) * w00 + Color.green(c10) * w10 + Color.green(c01) * w01 + Color.green(c11) * w11).roundToInt().coerceIn(0, 255)
    val b = (Color.blue(c00) * w00 + Color.blue(c10) * w10 + Color.blue(c01) * w01 + Color.blue(c11) * w11).roundToInt().coerceIn(0, 255)
    return Color.argb(a, r, g, b)
}
