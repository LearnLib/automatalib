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
import net.automatalib.automaton.fsa.MutableNFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.fsa.impl.CompactNFA;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.structure.NFAStructure;
import net.automatalib.serialization.json.util.Util;

/**
 * A specification for {@link NFA}s.
 *
 * @param inputs
 *         the inputs of the NFA
 * @param structure
 *         the structure of the NFA
 */
@Json
public record NFASpecification(RegularInputs inputs, NFAStructure structure) implements Specification {

    public InputModelData<String, NFA<?, String>> toNFA() {
        return toNFA(Function.identity());
    }

    public <I> InputModelData<I, NFA<?, I>> toNFA(Function<String, I> inputParser) {
        return toNFA(inputParser, new CompactNFA.Creator<>());
    }

    public <I, A extends MutableNFA<?, I>> InputModelData<I, NFA<?, I>> toNFA(Function<String, I> inputParser,
                                                                              AutomatonCreator<A, I> creator) {
        final Alphabet<String> alphabet = inputs.toAlphabet();
        final Alphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> mapping = translated.translateFrom(alphabet);

        final A nfa = creator.createAutomaton(translated);

        structure.toNFA(nfa, mapping);

        return new InputModelData<>(nfa, translated);
    }

    public static <I> NFASpecification fromNFA(NFA<?, I> nfa, Collection<? extends I> inputs) {
        return fromNFAInternal(nfa, inputs);
    }

    private static <S, I> NFASpecification fromNFAInternal(NFA<S, I> nfa, Collection<? extends I> inputs) {
        final List<String> alphabet = Util.extractAlphabet(inputs);
        final NFAStructure structure = NFAStructure.fromNFA(nfa, inputs);
        return new NFASpecification(new RegularInputs(alphabet), structure);
    }

}
