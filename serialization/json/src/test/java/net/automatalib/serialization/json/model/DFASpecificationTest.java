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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.serialization.json.model.structure.DFAStructure;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DFASpecificationTest {

    @Test
    public void testDeSerialization() {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var src = RandomAutomata.randomDFA(new Random(42), 15, alphabet);
        var specification = DFASpecification.fromDFA(src, alphabet);
        var tgt = specification.toDFA();

        Assert.assertEquals(tgt.alphabet, alphabet);
        Assert.assertTrue(Automata.testEquivalence(tgt.model, src, alphabet));
    }

    @Test
    public void testShuffledTransitionSerialization() {
        var random = new Random(42);
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var dfa = RandomAutomata.randomDFA(random, 15, alphabet);

        var structure = DFAStructure.fromDFA(dfa, alphabet);
        var shuffledTransitions = new ArrayList<>(structure.transitions());

        Collections.shuffle(shuffledTransitions, random);

        var freshModel = new CompactDFA<>(alphabet);
        var shuffledStructure = new DFAStructure(structure.initial(), structure.accepting(), shuffledTransitions);
        shuffledStructure.toDFA(freshModel, x -> x);

        Assert.assertTrue(Automata.testEquivalence(dfa, freshModel, alphabet));
    }
}
