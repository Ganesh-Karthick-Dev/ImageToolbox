/*
 * Pixelora Studio — Derivative work based on ImageToolbox (Apache 2.0)
 * Copyright (c) 2026 Ganesh Karthick
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the Apache License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.t8rin.imagetoolbox.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainAspectRatioTest {

    @Test
    fun defaultListIncludesPassportAndSignatureRatios() {
        val numericRatios = DomainAspectRatio.defaultList
            .filterIsInstance<DomainAspectRatio.Numeric>()

        assertTrue(
            numericRatios.any { it.widthProportion == 7f && it.heightProportion == 9f }
        )
        assertTrue(
            numericRatios.any { it.widthProportion == 3f && it.heightProportion == 1f }
        )
        assertTrue(
            numericRatios.any { it.widthProportion == 7f && it.heightProportion == 3f }
        )
    }

    @Test
    fun passportRatioMatches35By45MillimeterProportion() {
        val passportRatio = DomainAspectRatio.Numeric(7f, 9f)
        assertEquals(35f / 45f, passportRatio.value, 0.0001f)
    }
}
