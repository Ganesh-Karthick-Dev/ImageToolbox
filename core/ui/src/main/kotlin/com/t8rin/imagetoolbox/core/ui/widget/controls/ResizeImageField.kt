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

package com.t8rin.imagetoolbox.core.ui.widget.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import com.t8rin.imagetoolbox.core.resources.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.t8rin.imagetoolbox.core.domain.image.model.ImageFormat
import com.t8rin.imagetoolbox.core.domain.image.model.ImageInfo
import com.t8rin.imagetoolbox.core.domain.model.IntegerSize
import com.t8rin.imagetoolbox.core.resources.R
import com.t8rin.imagetoolbox.core.resources.icons.Calculate
import com.t8rin.imagetoolbox.core.ui.utils.helper.ImageUtils
import com.t8rin.imagetoolbox.core.ui.utils.helper.ImageUtils.restrict
import com.t8rin.imagetoolbox.core.ui.widget.dialogs.CalculatorDialog
import com.t8rin.imagetoolbox.core.ui.widget.enhanced.EnhancedChip
import com.t8rin.imagetoolbox.core.ui.widget.enhanced.EnhancedIconButton
import com.t8rin.imagetoolbox.core.ui.widget.enhanced.enhancedFlingBehavior
import com.t8rin.imagetoolbox.core.ui.widget.modifier.ShapeDefaults
import com.t8rin.imagetoolbox.core.ui.widget.modifier.animateContentSizeNoClip
import com.t8rin.imagetoolbox.core.ui.widget.modifier.container
import com.t8rin.imagetoolbox.core.ui.widget.modifier.fadingEdges
import com.t8rin.imagetoolbox.core.ui.widget.text.AutoSizeText
import com.t8rin.imagetoolbox.core.ui.widget.text.RoundedTextField

@Composable
fun ResizeImageField(
    imageInfo: ImageInfo,
    originalSize: IntegerSize?,
    onWidthChange: (Int) -> Unit,
    onHeightChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showWarning: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = ShapeDefaults.extraLarge
) {
    Column(
        modifier = modifier
            .container(shape = shape)
            .padding(8.dp)
            .animateContentSizeNoClip()
    ) {
        Row {
            val widthField: @Composable RowScope.() -> Unit = {
                ResizeImageFieldImpl(
                    value = imageInfo.width.takeIf { it > 0 }
                        .let { it ?: "" }
                        .toString(),
                    onValueChange = { value ->
                        val maxValue = if (imageInfo.height > 0) {
                            (ImageUtils.Dimens.MAX_IMAGE_SIZE / imageInfo.height).coerceAtMost(32768)
                        } else 32768

                        onWidthChange(
                            value
                                .restrict(maxValue)
                                .toIntOrNull() ?: 0
                        )
                    },
                    shape = ShapeDefaults.smallStart,
                    label = {
                        AutoSizeText(
                            stringResource(
                                R.string.width,
                                originalSize?.width?.toString() ?: ""
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = enabled
                )
            }
            val heightField: @Composable RowScope.() -> Unit = {
                ResizeImageFieldImpl(
                    value = imageInfo.height.takeIf { it > 0 }
                        .let { it ?: "" }
                        .toString(),
                    onValueChange = { value ->
                        val maxValue = if (imageInfo.width > 0) {
                            (ImageUtils.Dimens.MAX_IMAGE_SIZE / imageInfo.width).coerceAtMost(32768)
                        } else 32768

                        onHeightChange(
                            value
                                .restrict(maxValue)
                                .toIntOrNull() ?: 0
                        )
                    },
                    shape = ShapeDefaults.smallEnd,
                    label = {
                        AutoSizeText(
                            stringResource(
                                R.string.height,
                                originalSize?.height?.toString()
                                    ?: ""
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = enabled
                )
            }

            widthField()
            Spacer(modifier = Modifier.width(4.dp))
            heightField()
        }
        Spacer(modifier = Modifier.height(8.dp))
        QuickExactDimensionsRow(
            currentWidth = imageInfo.width,
            currentHeight = imageInfo.height,
            enabled = enabled,
            onApply = { width, height ->
                onWidthChange(width)
                onHeightChange(height)
            }
        )
        IcoSizeWarning(
            visible = imageInfo.run {
                imageFormat == ImageFormat.Ico && (width > 256 || height > 256)
            }
        )
        OOMWarning(visible = showWarning)
    }
}

@Composable
internal fun ResizeImageFieldImpl(
    modifier: Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    shape: Shape,
    enabled: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    var showCalculator by rememberSaveable {
        mutableStateOf(false)
    }

    RoundedTextField(
        value = value,
        onValueChange = onValueChange,
        shape = shape,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        label = label,
        endIcon = {
            AnimatedVisibility(
                visible = isFocused,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                EnhancedIconButton(
                    onClick = {
                        showCalculator = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null
                    )
                }
            }
        },
        modifier = modifier,
        interactionSource = interactionSource,
        enabled = enabled
    )

    CalculatorDialog(
        visible = showCalculator,
        onDismiss = { showCalculator = false },
        initialValue = value.toBigDecimalOrNull(),
        onValueChange = { onValueChange(it.toInt().toString()) }
    )
}

private data class QuickDimensionPreset(
    val label: String,
    val width: Int,
    val height: Int
)

@Composable
private fun QuickExactDimensionsRow(
    currentWidth: Int,
    currentHeight: Int,
    enabled: Boolean,
    onApply: (width: Int, height: Int) -> Unit
) {
    val presets = remember {
        listOf(
            QuickDimensionPreset("413×531 Passport", 413, 531),
            QuickDimensionPreset("600×600 2×2\" ID", 600, 600),
            QuickDimensionPreset("200×230 Exam ID", 200, 230),
            QuickDimensionPreset("300×100 Sign", 300, 100),
            QuickDimensionPreset("140×60 Portal Sign", 140, 60),
            QuickDimensionPreset("1080×1080 Square", 1080, 1080),
            QuickDimensionPreset("1920×1080 FHD", 1920, 1080)
        )
    }
    val listState = rememberLazyListState()

    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .fadingEdges(listState),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        flingBehavior = enhancedFlingBehavior()
    ) {
        items(
            items = presets,
            key = { it.label }
        ) { preset ->
            val selected = currentWidth == preset.width && currentHeight == preset.height
            EnhancedChip(
                selected = selected,
                onClick = if (enabled) {
                    { onApply(preset.width, preset.height) }
                } else null,
                selectedColor = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small,
                defaultMinSize = 30.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}