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

package com.t8rin.imagetoolbox.texture_generation.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.jhlabs.ArrayColormap
import com.jhlabs.BrushedMetalFilter
import com.jhlabs.CausticsFilter
import com.jhlabs.CellularFilter
import com.jhlabs.CheckFilter
import com.jhlabs.Colormap
import com.jhlabs.FBMFilter
import com.jhlabs.JhFilter
import com.jhlabs.MarbleTexFilter
import com.jhlabs.PlasmaFilter
import com.jhlabs.QuiltFilter
import com.jhlabs.WoodFilter
import com.t8rin.fast_noise.texture.maze.MazeTextureGenerator
import com.t8rin.fast_noise.texture.maze.MazeTextureParameters
import com.t8rin.imagetoolbox.core.domain.coroutines.DispatchersHolder
import com.t8rin.imagetoolbox.core.domain.utils.runSuspendCatching
import com.t8rin.imagetoolbox.core.utils.appContext
import com.t8rin.imagetoolbox.texture_generation.domain.TextureGenerator
import com.t8rin.imagetoolbox.texture_generation.domain.model.TextureFilterType
import com.t8rin.imagetoolbox.texture_generation.domain.model.TextureParams
import com.t8rin.imagetoolbox.texture_generation.domain.model.TruchetColorMode
import com.t8rin.imagetoolbox.texture_generation.domain.model.TruchetType
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import com.t8rin.fast_noise.texture.maze.MazeAlgorithm as NativeMazeAlgorithm

internal class AndroidTextureGenerator @Inject constructor(
    dispatchersHolder: DispatchersHolder
) : TextureGenerator<Bitmap>, DispatchersHolder by dispatchersHolder {

    override suspend fun generateTexture(
        width: Int,
        height: Int,
        textureParams: TextureParams,
        onFailure: (Throwable) -> Unit
    ): Bitmap? = withContext(defaultDispatcher) {
        runSuspendCatching {
            if (textureParams.textureFilterType.pattern != null) {
                runInterruptible { generatePatternTexture(width, height, textureParams) }
            } else if (textureParams.textureFilterType.isRaymarch) {
                val environment = textureParams.raymarchParams.environment
                    ?.takeIf(String::isNotBlank)?.let { data ->
                        appContext.imageLoader.execute(
                            ImageRequest.Builder(appContext)
                                .data(data)
                                .size(2048)
                                .allowHardware(false)
                                .build()
                        ).image?.toBitmap() ?: error("Unable to load environment image")
                    }
                runInterruptible {
                    generateRaymarchTexture(
                        width,
                        height,
                        textureParams,
                        environment = environment
                    )
                }
            } else if (textureParams.textureFilterType.isFastNoise) {
                runInterruptible {
                    createFastNoiseTexture(
                        width = width,
                        height = height,
                        type = textureParams.textureFilterType,
                        params = requireNotNull(textureParams.fastNoiseParams)
                    )
                }
            } else if (textureParams.textureFilterType == TextureFilterType.Maze) {
                runInterruptible {
                    val params = textureParams.mazeParams
                    MazeTextureGenerator().generate(
                        width = width,
                        height = height,
                        parameters = MazeTextureParameters(
                            seed = params.seed,
                            columns = params.columns,
                            rows = params.rows,
                            algorithm = NativeMazeAlgorithm.valueOf(params.algorithm.name),
                            wallWidth = params.wallWidth,
                            padding = params.padding,
                            openings = params.openings,
                            wallColor = textureParams.foregroundColor.colorInt,
                            backgroundColor = textureParams.backgroundColor.colorInt,
                            directionBias = params.directionBias,
                            branching = params.branching,
                            braid = params.braid
                        )
                    )
                }
            } else if (textureParams.textureFilterType.isProceduralSpecial) {
                runInterruptible {
                    generateProceduralSpecialTexture(width, height, textureParams)
                }
            } else {
                createFilter(textureParams).filter(
                    createBitmap(width, height).apply {
                        val sourceColor = when (textureParams.textureFilterType) {
                            TextureFilterType.Cellular,
                            TextureFilterType.Plasma -> textureParams.color.colorInt

                            else -> Color.TRANSPARENT
                        }
                        eraseColor(sourceColor)
                    }
                )
            }
        }.onFailure(onFailure).getOrNull()
    }

    private fun createFilter(
        textureParams: TextureParams
    ): JhFilter = when (textureParams.textureFilterType) {
        TextureFilterType.BrushedMetal -> BrushedMetalFilter().apply {
            color = textureParams.color.colorInt
            radius = textureParams.radius
            amount = textureParams.amount
            monochrome = textureParams.monochrome
            shine = textureParams.shine
        }

        TextureFilterType.Caustics -> CausticsFilter().apply {
            scale = textureParams.scale
            brightness = textureParams.brightness
            amount = textureParams.amount
            turbulence = textureParams.turbulence
            dispersion = textureParams.dispersion
            time = textureParams.time
            samples = textureParams.samples
            bgColor = textureParams.backgroundColor.colorInt
        }

        TextureFilterType.Cellular -> CellularFilter().apply {
            setScale(textureParams.scale)
            setStretch(textureParams.stretch)
            setAngle(textureParams.angleRadians)
            setAngleCoefficient(textureParams.angleCoefficient)
            gradientCoefficient = textureParams.gradientCoefficient
            f1 = textureParams.f1
            f2 = textureParams.f2
            f3 = textureParams.f3
            f4 = textureParams.f4
            setRandomness(textureParams.randomness)
            setGridType(textureParams.gridType.value)
            setDistancePower(textureParams.distancePower)
            setTurbulence(textureParams.turbulence)
            setAmount(textureParams.amount)
            gain = textureParams.gain
            bias = textureParams.bias
            useColor = true
        }

        TextureFilterType.Check -> CheckFilter().apply {
            foreground = textureParams.foregroundColor.colorInt
            background = textureParams.backgroundColor.colorInt
            xScale = textureParams.xScale
            yScale = textureParams.yScale
            fuzziness = textureParams.fuzziness
            angle = textureParams.angleRadians
        }

        TextureFilterType.FBM -> FBMFilter().apply {
            amount = textureParams.amount
            scale = textureParams.scale
            stretch = textureParams.stretch
            angle = textureParams.angleRadians
            octaves = textureParams.octaves
            h = textureParams.h
            lacunarity = textureParams.lacunarity
            gain = textureParams.gain
            bias = textureParams.bias
        }

        TextureFilterType.Marble -> MarbleTexFilter().apply {
            scale = textureParams.scale
            stretch = textureParams.stretch
            angle = textureParams.angleRadians
            turbulence = textureParams.turbulence
            turbulenceFactor = textureParams.turbulenceFactor
        }

        TextureFilterType.Plasma -> PlasmaFilter().apply {
            turbulence = textureParams.turbulence
            scaling = textureParams.scaling
            useImageColors = false
            val base = FloatArray(3).also {
                Color.colorToHSV(textureParams.color.colorInt, it)
            }
            colormap = ArrayColormap(IntArray(256) { index ->
                val position = index / 255f
                Color.HSVToColor(
                    Color.alpha(textureParams.color.colorInt),
                    floatArrayOf(
                        (base[0] + position * 200f) % 360f,
                        0.5f + base[1] * 0.4f,
                        0.15f + position * 0.85f
                    )
                )
            })
        }

        TextureFilterType.Quilt -> QuiltFilter().apply {
            iterations = textureParams.iterations
            a = textureParams.a
            b = textureParams.b
            c = textureParams.c
            d = textureParams.d
            k = textureParams.k
            colormap = Colormap { density ->
                ColorUtils.blendARGB(
                    textureParams.backgroundColor.colorInt,
                    textureParams.foregroundColor.colorInt,
                    density.coerceIn(0f, 1f).pow(0.3f)
                )
            }
        }

        TextureFilterType.Wood -> WoodFilter().apply {
            rings = textureParams.rings
            turbulence = textureParams.turbulence
            gain = textureParams.gain
            bias = textureParams.bias
            scale = textureParams.scale
            stretch = textureParams.stretch
            angle = textureParams.angleRadians
        }

        else -> error("Unsupported JH Labs texture type: ${textureParams.textureFilterType}")
    }

    private fun generateProceduralSpecialTexture(
        width: Int,
        height: Int,
        textureParams: TextureParams
    ): Bitmap = when (textureParams.textureFilterType) {
        TextureFilterType.OrganicFibers -> generateOrganicFibers(width, height, textureParams)
        TextureFilterType.GmicReactionDiffusion -> generateReactionDiffusion(width, height, textureParams)
        TextureFilterType.Truchet -> generateTruchet(width, height, textureParams)
        else -> error("Unsupported procedural texture type: ${textureParams.textureFilterType}")
    }

    private fun generateOrganicFibers(
        width: Int,
        height: Int,
        textureParams: TextureParams
    ): Bitmap {
        val params = textureParams.gmicTextureParams.organicFibers
        val bitmap = createBitmap(width, height).apply { eraseColor(0xFF13111C.toInt()) }
        val canvas = Canvas(bitmap)
        val rng = Random(params.palette.ordinal * 997 + params.iterations)
        val baseHue = (params.palette.ordinal * 37f) % 360f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (params.particleThickness / 4f).coerceIn(1f, 8f)
            strokeCap = Paint.Cap.ROUND
            alpha = ((params.opacity / 100f) * 200f).toInt().coerceIn(30, 220)
        }
        val strandCount = (params.agentDensity * 12f).toInt().coerceIn(60, 600)
        val steps = params.iterations.coerceIn(8, 40)
        val stepLen = params.motionDistance.coerceAtLeast(2) * 3f
        repeat(strandCount) { idx ->
            var x = rng.nextFloat() * width
            var y = rng.nextFloat() * height
            var angle = (rng.nextInt(params.orientations.coerceAtLeast(1)) * (2.0 * PI / params.orientations.coerceAtLeast(1))).toFloat()
            val hue = (baseHue + (idx % 5) * 18f) % 360f
            paint.color = Color.HSVToColor(paint.alpha, floatArrayOf(hue, 0.72f, 0.92f))
            repeat(steps) {
                val nx = x + cos(angle) * stepLen
                val ny = y + sin(angle) * stepLen
                canvas.drawLine(x, y, nx, ny, paint)
                angle += (rng.nextFloat() - 0.5f) * (params.motionAngle * (PI.toFloat() / 180f))
                x = nx
                y = ny
            }
        }
        return bitmap
    }

    private fun generateReactionDiffusion(
        width: Int,
        height: Int,
        textureParams: TextureParams
    ): Bitmap {
        val params = textureParams.gmicTextureParams.reactionDiffusion
        val bitmap = createBitmap(width, height)
        val pixels = IntArray(width * height)
        val freq = (12f / params.size.coerceAtLeast(1f)).coerceIn(0.4f, 6f) * 0.06f
        val threshold = (0.5f + (params.iterations - 5) * 0.02f).coerceIn(0.25f, 0.75f)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val n = 0.5f + 0.25f * sin(x * freq + cos(y * freq * 0.8f)) +
                    0.25f * cos(y * freq - sin(x * freq * 0.9f))
                val v = ((n - (threshold - 0.12f)) / 0.24f).coerceIn(0f, 1f)
                val c = (v * 255f).toInt().coerceIn(0, 255)
                pixels[y * width + x] = Color.rgb(c, c, c)
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap
    }

    private fun generateTruchet(
        width: Int,
        height: Int,
        textureParams: TextureParams
    ): Bitmap {
        val params = textureParams.gmicTextureParams.truchet
        val bg = when (params.colorMode) {
            TruchetColorMode.BlackOnWhite -> Color.WHITE
            TruchetColorMode.WhiteOnTransparent,
            TruchetColorMode.BlackOnTransparent -> Color.TRANSPARENT
            else -> Color.BLACK
        }
        val fg = when (params.colorMode) {
            TruchetColorMode.BlackOnWhite,
            TruchetColorMode.BlackOnTransparent -> Color.BLACK
            else -> Color.WHITE
        }
        val bitmap = createBitmap(width, height).apply { eraseColor(bg) }
        val canvas = Canvas(bitmap)
        val tile = params.scale.coerceIn(12, 160).toFloat()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = fg
            strokeWidth = params.radius.coerceIn(2, (tile / 2f).toInt().coerceAtLeast(2)).toFloat()
            strokeCap = Paint.Cap.ROUND
        }
        val rng = Random(params.scale * 31 + params.radius)
        val cols = (width / tile).toInt() + 2
        val rows = (height / tile).toInt() + 2
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val x0 = c * tile
                val y0 = r * tile
                val flip = rng.nextBoolean()
                if (params.colorMode == TruchetColorMode.Random) {
                    paint.color = Color.HSVToColor(floatArrayOf(rng.nextFloat() * 360f, 0.75f, 0.95f))
                }
                if (params.type == TruchetType.Straight) {
                    if (flip) {
                        canvas.drawLine(x0, y0, x0 + tile, y0 + tile, paint)
                    } else {
                        canvas.drawLine(x0 + tile, y0, x0, y0 + tile, paint)
                    }
                } else {
                    val half = tile / 2f
                    if (flip) {
                        canvas.drawArc(RectF(x0 - half, y0 - half, x0 + half, y0 + half), 0f, 90f, false, paint)
                        canvas.drawArc(RectF(x0 + half, y0 + half, x0 + 1.5f * tile, y0 + 1.5f * tile), 180f, 90f, false, paint)
                    } else {
                        canvas.drawArc(RectF(x0 + half, y0 - half, x0 + 1.5f * tile, y0 + half), 90f, 90f, false, paint)
                        canvas.drawArc(RectF(x0 - half, y0 + half, x0 + half, y0 + 1.5f * tile), 270f, 90f, false, paint)
                    }
                }
            }
        }
        return bitmap
    }
}

private val TextureParams.angleRadians: Float
    get() = Math.toRadians((angle % 360f).toDouble()).toFloat()

private val TextureFilterType.isProceduralSpecial: Boolean
    get() = this == TextureFilterType.OrganicFibers ||
            this == TextureFilterType.GmicReactionDiffusion ||
            this == TextureFilterType.Truchet
