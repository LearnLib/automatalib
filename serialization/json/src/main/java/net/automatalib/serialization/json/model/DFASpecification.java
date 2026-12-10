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
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.MutableDFA;
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.structure.DFAStructure;
import net.automatalib.serialization.json.util.Util;

/**
 * A specification for {@link DFA}s.
 *
 * @param inputs
 *         the inputs of the DFA
 * @param structure
 *         the structure of the DFA
 */
@Json
public record DFASpecification(RegularInputs inputs, DFAStructure structure) implements Specification {

    public InputModelData<String, DFA<?, String>> toDFA() {
        return toDFA(Function.identity());
    }

    public <I> InputModelData<I, DFA<?, I>> toDFA(Function<String, I> inputParser) {
        return toDFA(inputParser, new CompactDFA.Creator<>());
    }

    public <I, A extends MutableDFA<?, I>> InputModelData<I, DFA<?, I>> toDFA(Function<String, I> inputParser,
                                                                              AutomatonCreator<A, I> creator) {
        final Alphabet<String> alphabet = inputs.toAlphabet();
        final Alphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> mapping = translated.translateFrom(alphabet);

        final A dfa = creator.createAutomaton(translated);

        structure.toDFA(dfa, mapping);

        return new InputModelData<>(dfa, translated);
    }

    public static <I> DFASpecification fromDFA(DFA<?, I> dfa, Collection<? extends I> inputs) {
        return fromDFAInternal(dfa, inputs);
    }

    private static <S, I> DFASpecification fromDFAInternal(DFA<S, I> dfa, Collection<? extends I> inputs) {
        final List<String> alphabet = Util.extractAlphabet(inputs);
        final DFAStructure structure = DFAStructure.fromDFA(dfa, inputs);
        return new DFASpecification(new RegularInputs(alphabet), structure);
    }
}
