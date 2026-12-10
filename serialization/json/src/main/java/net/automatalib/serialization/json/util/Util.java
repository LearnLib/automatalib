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
package net.automatalib.serialization.json.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import io.avaje.jsonb.Jsonb;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.concept.InitialState;
import net.automatalib.automaton.concept.StateIDs;
import net.automatalib.automaton.simple.SimpleAutomaton;
import net.automatalib.common.util.mapping.Mapping;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.input.VPAInputs;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * An (internal) utility class.
 */
public final class Util {

    /**
     * Static {@link Jsonb} instance so that we only scan for adapters once.
     */
    public static final Jsonb JSONB = Jsonb.builder().build();

    private Util() {
        // prevent instantiation
    }

    public static @Nullable <S, M extends SimpleAutomaton<S, ?> & InitialState<S>> String getInitialId(M model) {
        final S init = model.getInitialState();

        if (init == null) {
            return null;
        } else {
            final StateIDs<S> ids = model.stateIDs();
            final int id = ids.getStateId(init);
            return Integer.toString(id);
        }
    }

    public static <I> @Nullable I mapInitialCall(@Nullable String initialCall, Mapping<String, I> mapping) {
        if (initialCall == null) {
            return null;
        } else {
            return mapping.get(initialCall);
        }
    }

    public static <I> @Nullable String mapInitialProcedure(@Nullable I initialProcedure) {
        if (initialProcedure == null) {
            return null;
        } else {
            return Objects.toString(initialProcedure);
        }
    }

    public static <I> List<String> extractAlphabet(Collection<? extends I> inputs) {
        final List<String> result = new ArrayList<>(inputs.size());
        for (I s : inputs) {
            result.add(Objects.toString(s));
        }
        return result;
    }

    public static <I> Alphabet<I> buildAlphabet(Collection<String> inputs, Function<String, I> parser) {
        final List<I> symbols = new ArrayList<>(inputs.size());
        for (String i : inputs) {
            symbols.add(parser.apply(i));
        }
        return Alphabets.fromCollection(symbols);
    }

    public static <I> ProceduralInputs buildInputs(ProceduralInputAlphabet<I> alphabet,
                                                   Collection<? extends I> inputs) {
        final List<String> internalSymbols = filterAlphabet(alphabet.getInternalAlphabet(), inputs);
        final List<String> callSymbols = filterAlphabet(alphabet.getCallAlphabet(), inputs);
        return new ProceduralInputs(internalSymbols, callSymbols, Objects.toString(alphabet.getReturnSymbol()));
    }

    public static <I> VPAInputs buildInputs(VPAlphabet<I> alphabet, Collection<? extends I> inputs) {
        final List<String> internalSymbols = filterAlphabet(alphabet.getInternalAlphabet(), inputs);
        final List<String> callSymbols = filterAlphabet(alphabet.getCallAlphabet(), inputs);
        final List<String> returnSymbols = filterAlphabet(alphabet.getReturnAlphabet(), inputs);
        return new VPAInputs(internalSymbols, callSymbols, returnSymbols);
    }

    private static <I> List<String> filterAlphabet(Alphabet<I> alphabet, Collection<? extends I> filter) {
        final List<String> result = new ArrayList<>(alphabet.size());
        for (I i : alphabet) {
            if (filter.contains(i)) {
                result.add(Objects.toString(i));
            }
        }

        return result;
    }
}
