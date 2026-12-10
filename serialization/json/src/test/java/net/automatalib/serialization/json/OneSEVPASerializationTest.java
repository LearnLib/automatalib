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
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.random.RandomAutomata;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OneSEVPASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'b');
        var callAlphabet = Alphabets.closedCharStringRange('A', 'B');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Y');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var instance = OneSEVPASerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, vpa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var internalAlphabet = Alphabets.integers('a', 'c');
        var callAlphabet = Alphabets.integers('A', 'C');
        var returnAlphabet = Alphabets.integers('X', 'Z');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var parser = new CountingIntegerParser();
        var instance = OneSEVPASerializationProvider.getInstance(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, vpa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }

    @Test
    public void testNondeterministicModelInternal() throws IOException {
        var instance = OneSEVPASerializationProvider.getInstance();

        try (InputStream is = OneSEVPASerializationProvider.class.getResourceAsStream("/nondet_onesevpa_internal.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> instance.readModel(is));
        }
    }

    @Test
    public void testNondeterministicModelReturn() throws IOException {
        var instance = OneSEVPASerializationProvider.getInstance();

        try (InputStream is = OneSEVPASerializationProvider.class.getResourceAsStream("/nondet_onesevpa_return.json")) {
            Assert.assertThrows(IllegalArgumentException.class, () -> instance.readModel(is));
        }
    }

    @Test
    public void testRestrictedInputs() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('A', 'C');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var returnAlphabet = Alphabets.closedCharStringRange('X', 'Z');
        var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        var vpa = RandomAutomata.randomOneSEVPA(new Random(42), 15, alphabet, 0.5, 0.5, false);
        var instance = OneSEVPASerializationProvider.getInstance();
        var restrictedAlphabet = new DefaultVPAlphabet<>(Alphabets.closedCharStringRange('b', 'c'),
                                                         Alphabets.closedCharStringRange('A', 'B'),
                                                         Alphabets.fromArray("X", "Z"));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, vpa, restrictedAlphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertNotEquals(readModel.alphabet, alphabet);
            Assert.assertEquals(readModel.alphabet, restrictedAlphabet);
            Assert.assertThrows(IllegalArgumentException.class,
                                () -> OneSEVPAs.testEquivalence(readModel.model, vpa, alphabet));
            Assert.assertTrue(OneSEVPAs.testEquivalence(readModel.model, vpa, restrictedAlphabet));
        }
    }
}
