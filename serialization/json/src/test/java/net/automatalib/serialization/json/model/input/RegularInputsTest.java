/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of AutomataLib <https://automatalib.net>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.automatalib.serialization.json.model.input;

import net.automatalib.alphabet.impl.Alphabets;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegularInputsTest {

    @Test
    public void testInputs() {
        var ints = Alphabets.integers(0, 8);
        var chars = Alphabets.closedCharStringRange('0', '8');

        var inputs = new RegularInputs(ints);

        Assert.assertEquals(inputs.toAlphabet(), chars);
        Assert.assertEquals(inputs.toAlphabet(Integer::parseInt), ints);
    }
}
