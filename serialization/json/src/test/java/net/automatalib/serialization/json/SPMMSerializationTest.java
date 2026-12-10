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
import net.automatalib.automaton.procedural.impl.StackSPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.automaton.transducer.impl.FastMealy;
import net.automatalib.automaton.transducer.impl.FastMealyState;
import net.automatalib.exception.FormatException;
import net.automatalib.util.automaton.procedural.SPMMs;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SPMMSerializationTest {

    @Test
    public void testStringSerialization() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var outputAlphabet = Alphabets.closedCharStringRange('x', 'z');
        var spmm = buildSPMM(internalAlphabet, callAlphabet, "R", outputAlphabet, "+", "-");
        var alphabet = spmm.getInputAlphabet();
        var instance = SPMMSerializationProvider.getInstance();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, spmm, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(SPMMs.testEquivalence(readModel.model, spmm, alphabet));
        }
    }

    @Test
    public void testCustomSerialization() throws IOException, FormatException {
        var callAlphabet = Alphabets.characters('F', 'G');
        var internalAlphabet = Alphabets.characters('a', 'c');
        var outputAlphabet = Alphabets.characters('x', 'z');
        var spmm = buildSPMM(internalAlphabet, callAlphabet, 'R', outputAlphabet, '+', '-');
        var alphabet = spmm.getInputAlphabet();
        var instance = SPMMSerializationProvider.getInstance(str -> str.charAt(0), str -> str.charAt(0));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, spmm, alphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertEquals(readModel.alphabet, alphabet);
            Assert.assertTrue(SPMMs.testEquivalence(readModel.model, spmm, alphabet));
        }
    }

    @Test
    public void testRestrictedInputs() throws IOException, FormatException {
        var callAlphabet = Alphabets.closedCharStringRange('F', 'G');
        var internalAlphabet = Alphabets.closedCharStringRange('a', 'c');
        var outputAlphabet = Alphabets.closedCharStringRange('x', 'z');
        var spmm = buildSPMM(internalAlphabet, callAlphabet, "R", outputAlphabet, "+", "-");
        var alphabet = spmm.getInputAlphabet();
        var instance = SPMMSerializationProvider.getInstance();

        var restrictedAlphabet = new DefaultProceduralInputAlphabet<>(Alphabets.closedCharStringRange('a', 'b'),
                                                                      Alphabets.singleton("F"),
                                                                      "R");

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            instance.writeModel(baos, spmm, restrictedAlphabet);
            var readModel = instance.readModel(baos.toByteArray());

            Assert.assertNotEquals(readModel.alphabet, alphabet);
            Assert.assertEquals(readModel.alphabet, restrictedAlphabet);
            Assert.assertThrows(IllegalArgumentException.class,
                                () -> SPMMs.testEquivalence(readModel.model, spmm, alphabet));
            Assert.assertTrue(SPMMs.testEquivalence(readModel.model, spmm, restrictedAlphabet));
        }
    }

    public static <I, O> StackSPMM<?, I, ?, O> buildSPMM(Alphabet<I> internalAlphabet,
                                                         Alphabet<I> callAlphabet,
                                                         I returnSymbol,
                                                         Alphabet<O> outputAlphabet,
                                                         O outputSuccess,
                                                         O outputError) {

        final ProceduralInputAlphabet<I> alphabet =
                new DefaultProceduralInputAlphabet<>(internalAlphabet, callAlphabet, returnSymbol);

        final CompactMealy<I, O> pF = new CompactMealy<>(alphabet);

        final Integer f0 = pF.addInitialState();
        final Integer f1 = pF.addState();
        final Integer f2 = pF.addState();
        final Integer f3 = pF.addState();
        final Integer f4 = pF.addState();
        final Integer f5 = pF.addState();
        final Integer f6 = pF.addState();

        pF.setTransition(f0, internalAlphabet.getSymbol(0), f1, outputAlphabet.getSymbol(0));
        pF.setTransition(f0, internalAlphabet.getSymbol(1), f2, outputAlphabet.getSymbol(1));
        pF.setTransition(f0, callAlphabet.getSymbol(1), f5, outputSuccess);
        pF.setTransition(f0, returnSymbol, f6, outputSuccess);
        pF.setTransition(f1, callAlphabet.getSymbol(0), f3, outputSuccess);
        pF.setTransition(f1, returnSymbol, f6, outputSuccess);
        pF.setTransition(f2, callAlphabet.getSymbol(0), f4, outputSuccess);
        pF.setTransition(f2, returnSymbol, f6, outputSuccess);
        pF.setTransition(f3, internalAlphabet.getSymbol(0), f5, outputAlphabet.getSymbol(0));
        pF.setTransition(f4, internalAlphabet.getSymbol(1), f5, outputAlphabet.getSymbol(1));
        pF.setTransition(f5, returnSymbol, f6, outputSuccess);

        final FastMealy<I, O> pG = new FastMealy<>(alphabet);

        final FastMealyState<O> g0 = pG.addInitialState();
        final FastMealyState<O> g1 = pG.addState();
        final FastMealyState<O> g2 = pG.addState();
        final FastMealyState<O> g3 = pG.addState();
        final FastMealyState<O> g4 = pG.addState();

        pG.setTransition(g0, internalAlphabet.getSymbol(2), g1, outputAlphabet.getSymbol(2));
        pG.setTransition(g0, callAlphabet.getSymbol(0), g3, outputSuccess);
        pG.setTransition(g1, callAlphabet.getSymbol(1), g2, outputSuccess);
        pG.setTransition(g1, returnSymbol, g4, outputSuccess);
        pG.setTransition(g2, internalAlphabet.getSymbol(2), g3, outputAlphabet.getSymbol(2));
        pG.setTransition(g3, returnSymbol, g4, outputSuccess);

        // Map.of doesn't have a deterministic (hash-based) iteration order, so use this workaround instead
        final Map<I, MealyMachine<?, I, ?, O>> procedures = new HashMap<>(3);
        procedures.put(callAlphabet.getSymbol(0), pF);
        procedures.put(callAlphabet.getSymbol(1), pG);
        return new StackSPMM<>(alphabet, callAlphabet.getSymbol(0), outputSuccess, outputError, procedures);
    }
}
