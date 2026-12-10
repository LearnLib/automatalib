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
package net.automatalib.serialization.json.model;

import java.util.Random;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.util.automaton.random.RandomAutomata;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OneSEVPASpecificationTest {

    @Test
    public void testStringSerialization() {
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'b');
        var callAlphabet = Alphabets.closedCharStringRange('A', 'B');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Y');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var src = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var specification = OneSEVPASpecification.fromOneSEVPA(src, alphabet);
        var tgt = specification.toOneSEVPA();

        Assert.assertEquals(tgt.alphabet, alphabet);
        Assert.assertTrue(OneSEVPAs.testEquivalence(tgt.model, src, alphabet));
    }
}
