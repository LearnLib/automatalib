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
import java.util.HashMap;
import java.util.Map;

import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultProceduralInputAlphabet;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.automaton.fsa.impl.FastDFA;
import net.automatalib.automaton.fsa.impl.FastDFAState;
import net.automatalib.automaton.procedural.impl.StackSBA;
import net.automatalib.exception.FormatException;
import net.automatalib.util.automaton.procedural.SBAs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SBASerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var sba = buildSBA(internalAlphabet, callAlphabet, "R");
        var alphabet = sba.getInputAlphabet();
        var instance = SBASerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, sba, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(SBAs.testEquivalence(readModel.model, sba, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var callAlphabet = Alphabets.characters('F', 'G');
        var internalAlphabet = Alphabets.characters('a', 'c');
        var sba = buildSBA(internalAlphabet, callAlphabet, 'R');
        var alphabet = sba.getInputAlphabet();
        var instance = SBASerializationProvider.getInstance(str -> str.charAt(0));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, sba, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(SBAs.testEquivalence(readModel.model, sba, alphabet));
        }
    }

    @Test
    public void testRestrictedInputs() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var sba = buildSBA(internalAlphabet, callAlphabet, "R");
        var alphabet = sba.getInputAlphabet();
        var instance = SBASerializationProvider.getInstance();

        var restrictedAlphabet = new DefaultProceduralInputAlphabet<>(Alphabets.closedCharStringRange('a', 'b'),
                                                                      Alphabets.singleton("F"),
                                                                      "R");

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, sba, restrictedAlphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertNotEquals(readModel.alphabet, alphabet);
            Assert.assertEquals(readModel.alphabet, restrictedAlphabet);
            Assert.assertThrows(IllegalArgumentException.class,
                                () -> SBAs.testEquivalence(readModel.model, sba, alphabet));
            Assert.assertTrue(SBAs.testEquivalence(readModel.model, sba, restrictedAlphabet));
        }
    }

    public static <I> StackSBA<?, I> buildSBA(Alphabet<I> internalAlphabet, Alphabet<I> callAlphabet, I returnSymbol) {

        Assert.assertEquals(internalAlphabet.size(), 3);
        Assert.assertEquals(callAlphabet.size(), 2);

        final ProceduralInputAlphabet<I> alphabet =
                new DefaultProceduralInputAlphabet<>(internalAlphabet, callAlphabet, returnSymbol);

        final CompactDFA<I> pF = new CompactDFA<>(alphabet);

        final Integer f0 = pF.addInitialState(true);
        final Integer f1 = pF.addState(true);
        final Integer f2 = pF.addState(true);
        final Integer f3 = pF.addState(true);
        final Integer f4 = pF.addState(true);
        final Integer f5 = pF.addState(true);
        final Integer f6 = pF.addState(true);

        pF.setTransition(f0, internalAlphabet.getSymbol(0), f1);
        pF.setTransition(f0, internalAlphabet.getSymbol(1), f2);
        pF.setTransition(f0, callAlphabet.getSymbol(1), f5);
        pF.setTransition(f0, returnSymbol, f6);
        pF.setTransition(f1, callAlphabet.getSymbol(0), f3);
        pF.setTransition(f1, returnSymbol, f6);
        pF.setTransition(f2, callAlphabet.getSymbol(0), f4);
        pF.setTransition(f2, returnSymbol, f6);
        pF.setTransition(f3, internalAlphabet.getSymbol(0), f5);
        pF.setTransition(f4, internalAlphabet.getSymbol(1), f5);
        pF.setTransition(f5, returnSymbol, f6);

        final FastDFA<I> pG = new FastDFA<>(alphabet);

        final FastDFAState g0 = pG.addInitialState(true);
        final FastDFAState g1 = pG.addState(true);
        final FastDFAState g2 = pG.addState(true);
        final FastDFAState g3 = pG.addState(true);
        final FastDFAState g4 = pG.addState(true);

        pG.setTransition(g0, internalAlphabet.getSymbol(2), g1);
        pG.setTransition(g0, callAlphabet.getSymbol(0), g3);
        pG.setTransition(g1, callAlphabet.getSymbol(1), g2);
        pG.setTransition(g1, returnSymbol, g4);
        pG.setTransition(g2, internalAlphabet.getSymbol(2), g3);
        pG.setTransition(g3, returnSymbol, g4);

        // Map.of doesn't have a deterministic (hash-based) iteration order, so use this workaround instead
        final Map<I, DFA<?, I>> procedures = new HashMap<>(3);
        procedures.put(callAlphabet.getSymbol(0), pF);
        procedures.put(callAlphabet.getSymbol(1), pG);
        return new StackSBA<>(alphabet, callAlphabet.getSymbol(0), procedures);
    }
}
