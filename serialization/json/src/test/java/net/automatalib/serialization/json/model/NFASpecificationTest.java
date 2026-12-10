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
import java.util.function.Function;

import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.fsa.impl.CompactNFA;
import net.automatalib.serialization.json.model.structure.NFAStructure;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;
import net.automatalib.util.automaton.random.TabakovVardiRandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NFASpecificationTest {

    @Test
    public void testStringSerialization() {
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var src = TabakovVardiRandomAutomata.generateNFA(new Random(42), 15, 0.5f, 0.5f, alphabet);
        var specification = NFASpecification.fromNFA(src, alphabet);
        var tgt = specification.toNFA();

        Assert.assertEquals(tgt.alphabet, alphabet);
        Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(tgt.model, alphabet),
                                                   NFAs.determinize(src, alphabet),
                                                   alphabet));
    }

    @Test
    public void testShuffledTransitionSerialization() {
        var random = new Random(42);
        var alphabet = Alphabets.closedCharStringRange('a', 'k');
        var nfa = TabakovVardiRandomAutomata.generateNFA(random, 15, 0.5f, 0.5f, alphabet);

        var specification = NFAStructure.fromNFA(nfa, alphabet);
        var shuffledTransitions = new ArrayList<>(specification.transitions());

        Collections.shuffle(shuffledTransitions, random);

        var freshModel = new CompactNFA<>(alphabet);
        var shuffledSpec = new NFAStructure(specification.initials(), specification.accepting(), shuffledTransitions);
        shuffledSpec.toNFA(freshModel, Function.identity());

        Assert.assertTrue(Automata.testEquivalence(NFAs.determinize(freshModel, alphabet),
                                                   NFAs.determinize(nfa, alphabet),
                                                   alphabet));
    }
}
