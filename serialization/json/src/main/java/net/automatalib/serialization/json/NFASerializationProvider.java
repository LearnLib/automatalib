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
package net.automatalib.serialization.json;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Function;

import io.avaje.jsonb.JsonType;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.AutomatonCreator;
import net.automatalib.automaton.fsa.MutableNFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.fsa.impl.CompactNFA.Creator;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.NFASpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * A joint {@link InputModelSerializer} and {@link InputModelDeserializer} for JSON-based serialization of
 * {@link NFA}s.
 *
 * @param <I>
 *         input symbol type
 */
// technically not a singleton but "getInstance" still describes the functionality best
@SuppressWarnings({"PMD.SingletonClassReturningNewInstance", "PMD.SingleMethodSingleton"})
public final class NFASerializationProvider<I>
        implements InputModelSerializer<I, NFA<?, I>>, InputModelDeserializer<I, NFA<?, I>> {

    private static final NFASerializationProvider<String> INSTANCE = getInstance(Function.identity());
    private static final JsonType<NFASpecification> SERIALIZER = Util.JSONB.type(NFASpecification.class);

    private final Function<String, I> inputParser;
    private final AutomatonCreator<? extends MutableNFA<?, I>, I> creator;

    private NFASerializationProvider(Function<String, I> inputParser,
                                     AutomatonCreator<? extends MutableNFA<?, I>, I> creator) {
        this.inputParser = inputParser;
        this.creator = creator;
    }

    public static NFASerializationProvider<String> getInstance() {
        return INSTANCE;
    }

    public static <I> NFASerializationProvider<I> getInstance(Function<String, I> inputParser) {
        return getInstance(inputParser, new Creator<>());
    }

    public static <I> NFASerializationProvider<I> getInstance(Function<String, I> inputParser,
                                                              AutomatonCreator<? extends MutableNFA<?, I>, I> creator) {
        return new NFASerializationProvider<>(inputParser, creator);
    }

    @Override
    public void writeModel(OutputStream os, NFA<?, I> model, Alphabet<I> alphabet) {
        SERIALIZER.toJson(NFASpecification.fromNFA(model, alphabet), os);
    }

    @Override
    public InputModelData<I, NFA<?, I>> readModel(InputStream is) {
        return SERIALIZER.fromJson(is).toNFA(inputParser, creator);
    }
}
