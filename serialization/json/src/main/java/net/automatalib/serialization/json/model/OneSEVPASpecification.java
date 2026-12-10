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
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.concept.StateIDs;
import net.automatalib.automaton.vpa.MutableOneSEVPA;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.automaton.vpa.impl.DefaultOneSEVPA;
import net.automatalib.common.util.Triple;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.VPAInputs;
import net.automatalib.serialization.json.model.transition.InputTransition;
import net.automatalib.serialization.json.model.transition.ReturnTransition;
import net.automatalib.serialization.json.util.Util;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A specification for {@link OneSEVPA}s.
 *
 * @param inputs
 *         the input of the OneSEVPA
 * @param initial
 *         the initial location
 * @param accepting
 *         the accepting locations
 * @param internalTransitions
 *         the list of internal transitions
 * @param returnTransitions
 *         the list of return transitions
 */
@Json
public record OneSEVPASpecification(VPAInputs inputs, String initial, Set<String> accepting,
                                    List<InputTransition> internalTransitions, List<ReturnTransition> returnTransitions)
        implements Specification {

    public InputModelData<String, OneSEVPA<?, String>> toOneSEVPA() {
        return toOneSEVPA(Function.identity());
    }

    public <I> InputModelData<I, OneSEVPA<?, I>> toOneSEVPA(Function<String, I> inputParser) {
        return toOneSEVPA(inputParser, new DefaultOneSEVPA.Creator<>());
    }

    public <I, A extends MutableOneSEVPA<?, I>> InputModelData<I, OneSEVPA<?, I>> toOneSEVPA(Function<String, I> inputParser,
                                                                                             AutomatonCreator<A, I> creator) {
        final VPAlphabet<String> alphabet = inputs.toAlphabet();
        final VPAlphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> inputMapping = translated.translateFrom(alphabet);

        final MutableOneSEVPA<?, I> vpa = creator.createAutomaton(translated);

        return toOneSEVPA(vpa, translated, inputMapping);
    }

    private <L, I> InputModelData<I, OneSEVPA<?, I>> toOneSEVPA(MutableOneSEVPA<L, I> vpa,
                                                                VPAlphabet<I> translated,
                                                                Mapping<String, I> inputMapping) {
        final Map<String, L> stateMapping =
                adjacencyToAutomaton(vpa, accepting, internalTransitions, returnTransitions, inputMapping);

        final L iId = stateMapping.get(initial);
        if (iId != null) {
            vpa.setInitialState(iId);
        }

        return new InputModelData<>(vpa, translated);
    }

    public static <I> OneSEVPASpecification fromOneSEVPA(OneSEVPA<?, I> vpa, Collection<? extends I> inputs) {
        return fromOneSEVPAInternal(vpa, inputs);
    }

    private static <L, I> OneSEVPASpecification fromOneSEVPAInternal(OneSEVPA<L, I> vpa,
                                                                     Collection<? extends I> inputs) {

        final VPAlphabet<I> alphabet = vpa.getInputAlphabet();

        final Set<String> accepting = new HashSet<>();
        final List<InputTransition> internalTransitions = new ArrayList<>(vpa.size() * alphabet.getNumInternals());
        final List<ReturnTransition> returnTransitions =
                new ArrayList<>(vpa.size() * vpa.getNumStackSymbols() * alphabet.getNumReturns());

        automatonToAdjacency(vpa, inputs, accepting, internalTransitions, returnTransitions);

        @SuppressWarnings("nullness") // VPAs must not return an undefined initial state
        final @NonNull String initId = Util.getInitialId(vpa);

        return new OneSEVPASpecification(Util.buildInputs(vpa.getInputAlphabet(), inputs),
                                         initId,
                                         accepting,
                                         internalTransitions,
                                         returnTransitions);
    }

    private static <L, I> Map<String, L> adjacencyToAutomaton(MutableOneSEVPA<L, I> output,
                                                              Set<String> acceptingStates,
                                                              List<InputTransition> internalTransitions,
                                                              List<ReturnTransition> returnTransitions,
                                                              Mapping<String, I> inputMapping) {

        final Map<String, Map<String, String>> internalAdjacencyMap = new LinkedHashMap<>();
        final Map<String, Map<Triple<String, String, String>, String>> returnAdjacencyMap = new LinkedHashMap<>();

        for (InputTransition t : internalTransitions) {
            final String old =
                    internalAdjacencyMap.computeIfAbsent(t.src(), k -> new LinkedHashMap<>()).put(t.in(), t.tgt());
            if (old != null) {
                throw new IllegalArgumentException("OneSEVPA is not deterministic");
            }
        }
        for (ReturnTransition t : returnTransitions) {
            final String old = returnAdjacencyMap.computeIfAbsent(t.src(), k -> new LinkedHashMap<>())
                                                 .put(Triple.of(t.in(), t.callLoc(), t.callSym()), t.tgt());

            if (old != null) {
                throw new IllegalArgumentException("OneSEVPA is not deterministic");
            }
        }

        final Map<String, L> mapping = new HashMap<>();

        for (Entry<String, Map<String, String>> e : internalAdjacencyMap.entrySet()) {
            final String source = e.getKey();
            for (Entry<String, String> t : e.getValue().entrySet()) {
                final String label = t.getKey();
                final String target = t.getValue();

                L sId = mapping.get(source);

                if (sId == null) {
                    sId = output.addState(acceptingStates.contains(source));
                    mapping.put(source, sId);
                }

                L tId = mapping.get(target);

                if (tId == null) {
                    tId = output.addState(acceptingStates.contains(target));
                    mapping.put(target, tId);
                }

                output.setInternalSuccessor(sId, inputMapping.get(label), tId);
            }
        }
        for (Entry<String, Map<Triple<String, String, String>, String>> e : returnAdjacencyMap.entrySet()) {
            final String source = e.getKey();
            for (Entry<Triple<String, String, String>, String> t : e.getValue().entrySet()) {
                final String label = t.getKey().getFirst();
                final String callLoc = t.getKey().getSecond();
                final String callSym = t.getKey().getThird();
                final String target = t.getValue();

                L sId = mapping.get(source);

                if (sId == null) {
                    sId = output.addState(acceptingStates.contains(source));
                    mapping.put(source, sId);
                }

                L tId = mapping.get(target);

                if (tId == null) {
                    tId = output.addState(acceptingStates.contains(target));
                    mapping.put(target, tId);
                }

                L cId = mapping.get(callLoc);

                if (cId == null) {
                    cId = output.addState(acceptingStates.contains(callLoc));
                    mapping.put(callLoc, cId);
                }

                final int stackSym = output.encodeStackSym(cId, inputMapping.get(callSym));
                output.setReturnSuccessor(sId, inputMapping.get(label), stackSym, tId);
            }
        }

        return mapping;
    }

    private static <L, I> void automatonToAdjacency(OneSEVPA<L, I> vpa,
                                                    Collection<? extends I> inputs,
                                                    Set<String> accepting,
                                                    List<InputTransition> internalTransitions,
                                                    List<ReturnTransition> returnTransitions) {
        final VPAlphabet<I> alphabet = vpa.getInputAlphabet();
        final StateIDs<L> stateIDs = vpa.stateIDs();
        for (L s : vpa) {
            final int id = stateIDs.getStateId(s);
            final String label = Integer.toString(id);

            if (vpa.getStateProperty(s)) {
                accepting.add(label);
            }

            for (I i : inputs) {
                switch (alphabet.getSymbolType(i)) {
                    case INTERNAL -> {
                        final L iSucc = vpa.getInternalSuccessor(s, i);
                        if (iSucc != null) {
                            final int isId = stateIDs.getStateId(iSucc);
                            internalTransitions.add(new InputTransition(label,
                                                                        Objects.toString(i),
                                                                        Integer.toString(isId)));
                        }
                    }
                    case RETURN -> {
                        for (I callSym : alphabet.getCallAlphabet()) {
                            if (inputs.contains(callSym)) {
                                for (L callLoc : vpa) {
                                    final int sym = vpa.encodeStackSym(callLoc, callSym);
                                    final L rSucc = vpa.getReturnSuccessor(s, i, sym);
                                    if (rSucc != null) {
                                        final int rsId = stateIDs.getStateId(rSucc);
                                        final int csId = stateIDs.getStateId(callLoc);
                                        returnTransitions.add(new ReturnTransition(label,
                                                                                   Objects.toString(i),
                                                                                   Integer.toString(csId),
                                                                                   Objects.toString(callSym),
                                                                                   Integer.toString(rsId)));
                                    }
                                }
                            }
                        }
                    }
                    default -> {
                        //do nothing
                    }
                }
            }
        }
    }
}
