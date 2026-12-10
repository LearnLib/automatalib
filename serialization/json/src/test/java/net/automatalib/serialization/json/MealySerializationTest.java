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
import net.automatalib.serialization.json.util.CountingCharacterParser;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MealySerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var instance = MealySerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, mealy, inputs);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, inputs);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, mealy, inputs));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var inputs = Alphabets.integers(0, 10);
        var outputs = Alphabets.characters('a', 'k');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var inputParser = new CountingIntegerParser();
        var outputParser = new CountingCharacterParser();
        var instance = MealySerializationProvider.getInstance(inputParser, outputParser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, mealy, inputs);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, inputs);
            Assert.assertTrue(Automata.testEquivalence(readModel.model, mealy, inputs));
        }

        Assert.assertEquals(inputParser.getInvocations(), inputs.size());
        Assert.assertEquals(outputParser.getInvocations(), outputs.size());
    }

    @Test
    public void testNondeterministicModel() throws IOException {
        var instance = MealySerializationProvider.getInstance();

        try (InputStream is = MealySerializationTest.class.getResourceAsStream("/nondet_mealy.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> instance.readModel(is));
        }
    }
}
