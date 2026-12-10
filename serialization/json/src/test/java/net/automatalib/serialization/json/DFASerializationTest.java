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
package net.automatalib.serialization.json;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DFASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var instance = DFASerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, dfa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, dfa, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.integers(0, 10);
        var dfa = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var parser = new CountingIntegerParser();
        var instance = DFASerializationProvider.getInstance(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, dfa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, dfa, alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }

    @Test
    public void testNondeterministicModel() throws IOException {
        var instance = DFASerializationProvider.getInstance();

        try (InputStream is = DFASerializationTest.class.getResourceAsStream("/nondet_dfa.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> instance.readModel(is));
        }
    }
}
