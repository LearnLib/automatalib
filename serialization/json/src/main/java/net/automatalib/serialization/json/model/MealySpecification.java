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

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.structure.MealyStructure;
import net.automatalib.serialization.json.util.Util;

/**
 * A specification for {@link MealyMachine}s.
 *
 * @param inputs
 *         the inputs of the Mealy machine
 * @param structure
 *         the structure of the Mealy machine
 */
@Json
public record MealySpecification(RegularInputs inputs, MealyStructure structure) implements Specification {

    public InputModelData<String, MealyMachine<?, String, ?, String>> toMealy() {
        return toMealy(Function.identity(), Function.identity());
    }

    public <I, O> InputModelData<I, MealyMachine<?, I, ?, O>> toMealy(Function<String, I> inputParser,
                                                                      Function<String, O> outputParser) {
        return toMealy(inputParser, outputParser, new CompactMealy.Creator<>());
    }

    public <I, O, A extends MutableMealyMachine<?, I, ?, O>> InputModelData<I, MealyMachine<?, I, ?, O>> toMealy(
            Function<String, I> inputParser,
            Function<String, O> outputParser,
            AutomatonCreator<A, I> creator) {
        final Alphabet<String> alphabet = inputs.toAlphabet();
        final Alphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> mapping = translated.translateFrom(alphabet);

        final A mealy = creator.createAutomaton(translated);

        structure.toMealy(mealy, mapping, outputParser);

        return new InputModelData<>(mealy, translated);
    }

    public static <I, O> MealySpecification fromMealy(MealyMachine<?, I, ?, O> mealy, Collection<? extends I> inputs) {
        return fromMealyInternal(mealy, inputs);
    }

    private static <S, I, T, O> MealySpecification fromMealyInternal(MealyMachine<S, I, T, O> mealy,
                                                                     Collection<? extends I> inputs) {
        final List<String> alphabet = Util.extractAlphabet(inputs);
        final MealyStructure structure = MealyStructure.fromMealy(mealy, inputs);
        return new MealySpecification(new RegularInputs(alphabet), structure);
    }
}
