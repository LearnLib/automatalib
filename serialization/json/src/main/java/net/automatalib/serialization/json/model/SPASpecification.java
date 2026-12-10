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
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.MutableDFA;
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.impl.StackSPA;
import net.automatalib.common.util.HashUtil;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.structure.DFAStructure;
import net.automatalib.serialization.json.util.Util;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A specification for {@link SPA}s.
 *
 * @param inputs
 *         the inputs of the SPA
 * @param initialCall
 *         the initials call symbol of the SPA
 * @param procedures
 *         a map from procedure identifiers to DFA structures
 */
@Json
public record SPASpecification(ProceduralInputs inputs, @Nullable String initialCall,
                               Map<String, DFAStructure> procedures) implements Specification {

    public InputModelData<String, SPA<?, String>> toSPA() {
        return toSPA(Function.identity());
    }

    public <I> InputModelData<I, SPA<?, I>> toSPA(Function<String, I> inputParser) {
        return toSPA(inputParser, new CompactDFA.Creator<>());
    }

    public <I, A extends MutableDFA<?, I>> InputModelData<I, SPA<?, I>> toSPA(Function<String, I> inputParser,
                                                                              AutomatonCreator<A, I> procCreator) {
        final ProceduralInputAlphabet<String> alphabet = inputs.toAlphabet();
        final ProceduralInputAlphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> mapping = translated.translateFrom(alphabet);

        final Alphabet<I> proceduralAlphabet = translated.getProceduralAlphabet();
        final Map<I, DFA<?, I>> procedureMap = new HashMap<>(HashUtil.capacity(procedures.size()));

        for (Entry<String, DFAStructure> e : procedures.entrySet()) {
            final A proc = procCreator.createAutomaton(proceduralAlphabet);
            e.getValue().toDFA(proc, mapping);
            procedureMap.put(mapping.get(e.getKey()), proc);
        }

        return new InputModelData<>(new StackSPA<>(translated, Util.mapInitialCall(initialCall, mapping), procedureMap), translated);
    }

    public static <I> SPASpecification fromSPA(SPA<?, I> spa, Collection<? extends I> inputs) {

        final Collection<I> proceduralInputs = spa.getProceduralInputs(inputs);
        final Map<String, DFAStructure> procedureMap = new HashMap<>();

        for (Entry<I, DFA<?, I>> e : spa.getProcedures().entrySet()) {
            final I procedure = e.getKey();
            if (inputs.contains(procedure)) {
                procedureMap.put(Objects.toString(procedure), DFAStructure.fromDFA(e.getValue(), proceduralInputs));
            }
        }

        return new SPASpecification(Util.buildInputs(spa.getInputAlphabet(), inputs),
                                    Util.mapInitialProcedure(spa.getInitialProcedure()),
                                    procedureMap);
    }
}
