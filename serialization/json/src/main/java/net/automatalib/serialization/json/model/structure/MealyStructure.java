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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.automaton.concept.StateIDs;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.common.util.Pair;
import net.automatalib.serialization.json.model.transition.InputOutputTransition;
import net.automatalib.serialization.json.util.Util;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A wrapper object for describing the structure of a {@link MealyMachine}.
 *
 * @param initial
 *         the initial state
 * @param transitions
 *         the list of transitions
 */
@Json
public record MealyStructure(@Nullable String initial, List<InputOutputTransition> transitions) {

    public <I, O> void toMealy(MutableMealyMachine<?, I, ?, O> output,
                               Function<String, I> inputMapping,
                               Function<String, O> outputParser) {
        toMealyInternal(output, inputMapping, outputParser);
    }

    private <S, I, O> void toMealyInternal(MutableMealyMachine<S, I, ?, O> output,
                                           Function<String, I> inputMapping,
                                           Function<String, O> outputMapping) {
        final Map<String, S> mapping = adjacencyToAutomaton(output, transitions, inputMapping, outputMapping);

        final S iId = mapping.get(initial);
        if (iId != null) {
            output.setInitialState(iId);
        }
    }

    public static <I, O> MealyStructure fromMealy(MealyMachine<?, I, ?, O> mealy, Collection<? extends I> inputs) {
        return fromMealyInternal(mealy, inputs);
    }

    private static <S, I, T, O> MealyStructure fromMealyInternal(MealyMachine<S, I, T, O> mealy,
                                                                 Collection<? extends I> inputs) {
        final String initId = Util.getInitialId(mealy);
        final List<InputOutputTransition> transitions = automatonToAdjacency(mealy, inputs);
        return new MealyStructure(initId, transitions);
    }

    private static <S, I, T, O> Map<String, S> adjacencyToAutomaton(MutableMealyMachine<S, I, T, O> mealyOutput,
                                                                    List<InputOutputTransition> transitions,
                                                                    Function<String, I> inputMapping,
                                                                    Function<String, O> outputParser) {

        final Map<String, O> outputMap = new HashMap<>();
        final Map<String, Map<String, Pair<O, String>>> adjacencyMap = new LinkedHashMap<>();

        for (InputOutputTransition t : transitions) {
            // type hints for checker framework
            final Pair<O, String> old = adjacencyMap.computeIfAbsent(t.src(), k -> new LinkedHashMap<>())
                                                    .put(t.in(),
                                                         Pair.<O, String>of(outputMap.computeIfAbsent(t.out(),
                                                                                                      outputParser),
                                                                            t.tgt()));
            if (old != null) {
                throw new IllegalArgumentException("Mealy machine is not deterministic");
            }
        }

        final Map<String, S> mapping = new HashMap<>();

        for (Entry<String, Map<String, Pair<O, String>>> e : adjacencyMap.entrySet()) {
            final String source = e.getKey();
            for (Entry<String, Pair<O, String>> t : e.getValue().entrySet()) {
                final String label = t.getKey();
                final O output = t.getValue().getFirst();
                final String target = t.getValue().getSecond();

                S sId = mapping.get(source);

                if (sId == null) {
                    sId = mealyOutput.addState();
                    mapping.put(source, sId);
                }

                S tId = mapping.get(target);

                if (tId == null) {
                    tId = mealyOutput.addState();
                    mapping.put(target, tId);
                }

                mealyOutput.addTransition(sId, inputMapping.apply(label), tId, output);
            }
        }

        return mapping;
    }

    private static <S, I, T, O> List<InputOutputTransition> automatonToAdjacency(MealyMachine<S, I, T, O> mealy,
                                                                                 Collection<? extends I> inputs) {

        final StateIDs<S> stateIDs = mealy.stateIDs();
        final List<InputOutputTransition> transitionsOutput = new ArrayList<>(mealy.size() * inputs.size());

        for (S s : mealy) {
            final int id = stateIDs.getStateId(s);
            for (I i : inputs) {
                for (T t : mealy.getTransitions(s, i)) {
                    int sid = stateIDs.getStateId(mealy.getSuccessor(t));
                    transitionsOutput.add(new InputOutputTransition(Integer.toString(id),
                                                                    Objects.toString(i),
                                                                    Objects.toString(mealy.getTransitionOutput(t)),
                                                                    Integer.toString(sid)));
                }
            }
        }

        return transitionsOutput;
    }
}
