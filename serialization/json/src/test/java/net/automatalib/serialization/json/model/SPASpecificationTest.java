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

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.procedural.impl.StackSPA;
import net.automatalib.serialization.json.SPASerializationTest;
import net.automatalib.util.automaton.procedural.SPAs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SPASpecificationTest {

    @Test
    public void testStringSerialization() {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var src = SPASerializationTest.buildSPA(internalAlphabet, callAlphabet, "R");
        var alphabet = src.getInputAlphabet();
        var specification = SPASpecification.fromSPA(src, alphabet);
        var tgt = specification.toSPA();

        Assert.assertEquals(tgt.alphabet, alphabet);
        Assert.assertTrue(SPAs.testEquivalence(tgt.model, src, alphabet));
    }

    @Test
    public void testNoInitialCall() {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var palindrome = SPASerializationTest.buildSPA(internalAlphabet, callAlphabet, "R");
        var alphabet = palindrome.getInputAlphabet();
        var src = new StackSPA<>(alphabet, null, palindrome.getProcedures());
        var specification = SPASpecification.fromSPA(src, alphabet);
        var tgt = specification.toSPA();

        Assert.assertEquals(tgt.alphabet, alphabet);
        Assert.assertTrue(SPAs.testEquivalence(tgt.model, src, alphabet));
    }
}
