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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.automaton.concept.StateIDs;
import net.automatalib.automaton.fsa.FiniteStateAcceptor;
import net.automatalib.automaton.fsa.MutableNFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.common.util.HashUtil;
import net.automatalib.serialization.json.model.transition.InputTransition;

/**
 * A wrapper object for describing the structure of a {@link NFA}.
 *
 * @param initials
 *         the initial states
 * @param accepting
 *         the accepting states
 * @param transitions
 *         the list of transitions
 */
@Json
public record NFAStructure(Set<String> initials, Set<String> accepting, List<InputTransition> transitions) {

    public <I> void toNFA(MutableNFA<?, I> output, Function<String, I> inputMapping) {
        toNFAInternal(output, inputMapping);
    }

    private <S, I> void toNFAInternal(MutableNFA<S, I> output, Function<String, I> inputMapping) {
        final Map<String, S> mapping = adjacencyToAutomaton(output, transitions, accepting, inputMapping);

        for (String init : initials) {
            final S s = mapping.get(init);
            if (s != null) {
                output.setInitial(s, true);
            }
        }
    }

    public static <I> NFAStructure fromNFA(NFA<?, I> nfa, Collection<? extends I> inputs) {
        return fromNFAInternal(nfa, inputs);
    }

    private static <S, I> NFAStructure fromNFAInternal(NFA<S, I> nfa, Collection<? extends I> inputs) {
        final Set<String> acceptingStates = new HashSet<>();
        final List<InputTransition> transitions = new ArrayList<>(nfa.size() * inputs.size());

        automatonToAdjacency(nfa, inputs, acceptingStates, transitions);

        final StateIDs<S> stateIDs = nfa.stateIDs();
        final Set<S> initialStates = nfa.getInitialStates();
        final Set<String> inits = new HashSet<>(HashUtil.capacity(initialStates.size()));

        for (S s : initialStates) {
            inits.add(Integer.toString(stateIDs.getStateId(s)));
        }

        return new NFAStructure(inits, acceptingStates, transitions);
    }

    private static <S, I> Map<String, S> adjacencyToAutomaton(MutableNFA<S, I> output,
                                                              List<InputTransition> transitions,
                                                              Set<String> acceptingStates,
                                                              Function<String, I> inputMapping) {

        final Map<String, Map<String, Set<String>>> adjacencyMap = new LinkedHashMap<>();
        for (InputTransition t : transitions) {
            adjacencyMap.computeIfAbsent(t.src(), k -> new LinkedHashMap<>())
                        .computeIfAbsent(t.in(), k -> new LinkedHashSet<>())
                        .add(t.tgt());
        }

        final Map<String, S> mapping = new HashMap<>();

        for (Entry<String, Map<String, Set<String>>> e : adjacencyMap.entrySet()) {
            final String source = e.getKey();
            for (Entry<String, Set<String>> t : e.getValue().entrySet()) {
                final String label = t.getKey();
                for (String target : t.getValue()) {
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

                    output.addTransition(sId, inputMapping.apply(label), tId);
                }
            }
        }

        return mapping;
    }

    public static <S, I> void automatonToAdjacency(FiniteStateAcceptor<S, I> fsa,
                                                   Collection<? extends I> inputs,
                                                   Set<String> acceptingStatesOutput,
                                                   List<InputTransition> transitionsOutput) {
        final StateIDs<S> stateIDs = fsa.stateIDs();
        for (S s : fsa) {
            final int id = stateIDs.getStateId(s);

            if (fsa.isAccepting(s)) {
                acceptingStatesOutput.add(Integer.toString(id));
            }

            for (I i : inputs) {
                for (S t : fsa.getTransitions(s, i)) {
                    int sid = stateIDs.getStateId(fsa.getSuccessor(t));
                    transitionsOutput.add(new InputTransition(Integer.toString(id),
                                                              Objects.toString(i),
                                                              Integer.toString(sid)));
                }
            }
        }
    }
}
