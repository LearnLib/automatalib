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
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.serialization.json.model.structure.MealyStructure;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MealySpecificationTest {

    @Test
    public void testDeSerialization() {
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var src = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);
        var specification = MealySpecification.fromMealy(src, inputs);
        var tgt = specification.toMealy();

        Assert.assertEquals(tgt.alphabet, inputs);
        Assert.assertTrue(Automata.testEquivalence(tgt.model, src, inputs));
    }

    @Test
    public void testShuffledTransitionSerialization() {
        var random = new Random(42);
        var inputs = Alphabets.closedCharStringRange('a', 'k');
        var outputs = Alphabets.closedCharStringRange('A', 'K');
        var mealy = RandomAutomata.randomMealy(new Random(42), 15, inputs, outputs);

        var specification = MealyStructure.fromMealy(mealy, inputs);
        var shuffledTransitions = new ArrayList<>(specification.transitions());

        Collections.shuffle(shuffledTransitions, random);

        var freshModel = new CompactMealy<String, String>(inputs);
        var shuffledSpec = new MealyStructure(specification.initial(), shuffledTransitions);
        shuffledSpec.toMealy(freshModel, Function.identity(), Function.identity());

        Assert.assertTrue(Automata.testEquivalence(mealy, freshModel, inputs));
    }
}
