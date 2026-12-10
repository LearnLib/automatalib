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
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.procedural.impl.StackSPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.common.util.HashUtil;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.structure.MealyStructure;
import net.automatalib.serialization.json.util.Util;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A specification for {@link SPMM}s.
 *
 * @param inputs
 *         the inputs of the SPMM
 * @param initialCall
 *         the initials call symbol of the SPMM
 * @param initialOutput
 *         the output of the initials call symbol of the SPMM
 * @param errorOutput
 *         the error output of the SPMM
 * @param procedures
 *         a map from procedure identifiers to DFA structures
 */
@Json
public record SPMMSpecification(ProceduralInputs inputs, @Nullable String initialCall, String initialOutput,
                                String errorOutput, Map<String, MealyStructure> procedures) implements Specification {

    public InputModelData<String, SPMM<?, String, ?, String>> toSPMM() {
        return toSPMM(Function.identity(), Function.identity());
    }

    public <I, O> InputModelData<I, SPMM<?, I, ?, O>> toSPMM(Function<String, I> inputParser,
                                                             Function<String, O> outputParser) {
        return toSPMM(inputParser, outputParser, new CompactMealy.Creator<>());
    }

    public <I, O, A extends MutableMealyMachine<?, I, ?, O>> InputModelData<I, SPMM<?, I, ?, O>> toSPMM(Function<String, I> inputParser,
                                                                                                        Function<String, O> outputParser,
                                                                                                        AutomatonCreator<A, I> procCreator) {
        final ProceduralInputAlphabet<String> alphabet = inputs.toAlphabet();
        final ProceduralInputAlphabet<I> translated = inputs.toAlphabet(inputParser);
        final Mapping<String, I> mapping = translated.translateFrom(alphabet);

        final Map<I, MealyMachine<?, I, ?, O>> procedureMap = new HashMap<>(HashUtil.capacity(procedures.size()));

        for (Entry<String, MealyStructure> e : procedures.entrySet()) {
            final A proc = procCreator.createAutomaton(translated);
            e.getValue().toMealy(proc, mapping, outputParser);
            procedureMap.put(mapping.get(e.getKey()), proc);
        }

        return new InputModelData<>(new StackSPMM<>(translated,
                                                    Util.mapInitialCall(initialCall, mapping),
                                                    outputParser.apply(initialOutput),
                                                    outputParser.apply(errorOutput),
                                                    procedureMap), translated);
    }

    public static <I, O> SPMMSpecification fromSPMM(SPMM<?, I, ?, O> spmm, Collection<? extends I> inputs) {

        final Collection<I> proceduralInputs = spmm.getProceduralInputs(inputs);
        final Map<String, MealyStructure> procedureMap = new HashMap<>();

        for (Entry<I, MealyMachine<?, I, ?, O>> e : spmm.getProcedures().entrySet()) {
            final I procedure = e.getKey();
            if (inputs.contains(procedure)) {
                procedureMap.put(Objects.toString(procedure), MealyStructure.fromMealy(e.getValue(), proceduralInputs));
            }
        }

        final I initialProcedure = spmm.getInitialProcedure();
        final O initialOutput;
        if (initialProcedure == null) {
            initialOutput = null;
        } else {
            initialOutput = spmm.computeOutput(Word.fromLetter(initialProcedure)).lastSymbol();
        }

        return new SPMMSpecification(Util.buildInputs(spmm.getInputAlphabet(), inputs),
                                     Util.mapInitialProcedure(spmm.getInitialProcedure()),
                                     Objects.toString(initialOutput),
                                     Objects.toString(spmm.getErrorOutput()),
                                     procedureMap);
    }
}
