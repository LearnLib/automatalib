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
import net.automatalib.automaton.vpa.MutableOneSEVPA;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.automaton.vpa.impl.DefaultOneSEVPA.Creator;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * A joint {@link InputModelSerializer} and {@link InputModelDeserializer} for JSON-based serialization of
 * {@link OneSEVPA}s.
 *
 * @param <I>
 *         input symbol type
 */
// technically not a singleton but "getInstance" still describes the functionality best
@SuppressWarnings({"PMD.SingletonClassReturningNewInstance", "PMD.SingleMethodSingleton"})
public final class OneSEVPASerializationProvider<I>
        implements InputModelSerializer<I, OneSEVPA<?, I>>, InputModelDeserializer<I, OneSEVPA<?, I>> {

    private static final OneSEVPASerializationProvider<String> INSTANCE = getInstance(Function.identity());
    private static final JsonType<OneSEVPASpecification> SERIALIZER = Util.JSONB.type(OneSEVPASpecification.class);

    private final Function<String, I> inputParser;
    private final AutomatonCreator<? extends MutableOneSEVPA<?, I>, I> creator;

    private OneSEVPASerializationProvider(Function<String, I> inputParser,
                                          AutomatonCreator<? extends MutableOneSEVPA<?, I>, I> creator) {
        this.inputParser = inputParser;
        this.creator = creator;
    }

    public static OneSEVPASerializationProvider<String> getInstance() {
        return INSTANCE;
    }

    public static <I> OneSEVPASerializationProvider<I> getInstance(Function<String, I> inputParser) {
        return getInstance(inputParser, new Creator<>());
    }

    public static <I> OneSEVPASerializationProvider<I> getInstance(Function<String, I> inputParser,
                                                                   AutomatonCreator<? extends MutableOneSEVPA<?, I>, I> creator) {
        return new OneSEVPASerializationProvider<>(inputParser, creator);
    }

    @Override
    public void writeModel(OutputStream os, OneSEVPA<?, I> model, Alphabet<I> alphabet) {
        SERIALIZER.toJson(OneSEVPASpecification.fromOneSEVPA(model, alphabet), os);
    }

    @Override
    public InputModelData<I, OneSEVPA<?, I>> readModel(InputStream is) {
        return SERIALIZER.fromJson(is).toOneSEVPA(inputParser, creator);
    }
}
