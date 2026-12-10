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
package net.automatalib.serialization.json.model.structure;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.MutableDFA;
import net.automatalib.serialization.json.model.transition.InputTransition;
import net.automatalib.serialization.json.util.Util;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A wrapper object for describing the structure of a {@link DFA}.
 *
 * @param initial
 *         the initial state
 * @param accepting
 *         the accepting states
 * @param transitions
 *         the list of transitions
 */
@Json
public record DFAStructure(@Nullable String initial, Set<String> accepting, List<InputTransition> transitions) {

    public <I> void toDFA(MutableDFA<?, I> output, Function<String, I> inputMapping) {
        toDFAInternal(output, inputMapping);
    }

    private <S, I> void toDFAInternal(MutableDFA<S, I> output, Function<String, I> inputMapping) {
        final Map<String, S> mapping = adjacencyToAutomaton(output, transitions, accepting, inputMapping);

        final S iId = mapping.get(initial);
        if (iId != null) {
            output.setInitialState(iId);
        }
    }

    public static <I> DFAStructure fromDFA(DFA<?, I> dfa, Collection<? extends I> inputs) {
        return fromDFAInternal(dfa, inputs);
    }

    private static <S, I> DFAStructure fromDFAInternal(DFA<S, I> dfa, Collection<? extends I> inputs) {
        final Set<String> acceptingStates = new HashSet<>();
        final List<InputTransition> transitions = new ArrayList<>(dfa.size() * inputs.size());

        NFAStructure.automatonToAdjacency(dfa, inputs, acceptingStates, transitions);

        final String initId = Util.getInitialId(dfa);

        return new DFAStructure(initId, acceptingStates, transitions);
    }

    private static <S, I> Map<String, S> adjacencyToAutomaton(MutableDFA<S, I> output,
                                                              List<InputTransition> transitions,
                                                              Set<String> acceptingStates,
                                                              Function<String, I> inputMapper) {

        final Map<String, Map<String, String>> adjacencyMap = new LinkedHashMap<>();

        for (InputTransition t : transitions) {
            final String old = adjacencyMap.computeIfAbsent(t.src(), k -> new LinkedHashMap<>()).put(t.in(), t.tgt());
            if (old != null) {
                throw new IllegalArgumentException("DFA is not deterministic");
            }
        }

        final Map<String, S> mapping = new HashMap<>();

        for (Entry<String, Map<String, String>> e : adjacencyMap.entrySet()) {
            final String source = e.getKey();
            for (Entry<String, String> t : e.getValue().entrySet()) {
                final String label = t.getKey();
                final String target = t.getValue();

                S sId = mapping.get(source);

                if (sId == null) {
                    sId = output.addState(acceptingStates.contains(source));
                    mapping.put(source, sId);
                }

                S tId = mapping.get(target);

                if (tId == null) {
                    tId = output.addState(acceptingStates.contains(target));
                    mapping.put(target, tId);
                }

                output.addTransition(sId, inputMapper.apply(label), tId);
            }
        }

        return mapping;
    }
}
