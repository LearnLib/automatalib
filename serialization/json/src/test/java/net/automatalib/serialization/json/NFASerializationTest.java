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
import java.util.Random;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.util.CountingIntegerParser;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;
import net.automatalib.util.automaton.random.TabakovVardiRandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NFASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var instance = NFASerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, nfa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readModel.model, alphabet),
                                                       NFAs.determinize(nfa, alphabet),
                                                       alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var alphabet = Alphabets.integers(0, 10);
        var nfa = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var parser = new CountingIntegerParser();
        var instance = NFASerializationProvider.getInstance(parser);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, nfa, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(readModel.model, alphabet),
                                                       NFAs.determinize(nfa, alphabet),
                                                       alphabet));
        }

        Assert.assertEquals(parser.getInvocations(), alphabet.size());
    }
}
