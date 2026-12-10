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
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy.Creator;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.SPMMSpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * A joint {@link InputModelSerializer} and {@link InputModelDeserializer} for JSON-based serialization of
 * {@link SPMM}s.
 *
 * @param <I>
 *         input symbol type
 * @param <O>
 *         output symbol type
 */
// technically not a singleton but "getInstance" still describes the functionality best
@SuppressWarnings({"PMD.SingletonClassReturningNewInstance", "PMD.SingleMethodSingleton"})
public final class SPMMSerializationProvider<I, O>
        implements InputModelSerializer<I, SPMM<?, I, ?, O>>, InputModelDeserializer<I, SPMM<?, I, ?, O>> {

    private static final SPMMSerializationProvider<String, String> INSTANCE =
            getInstance(Function.identity(), Function.identity());
    private static final JsonType<SPMMSpecification> SERIALIZER = Util.JSONB.type(SPMMSpecification.class);

    private final Function<String, I> inputParser;
    private final Function<String, O> outputParser;
    private final AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> procCreator;

    private SPMMSerializationProvider(Function<String, I> inputParser,
                                      Function<String, O> outputParser,
                                      AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> procCreator) {
        this.inputParser = inputParser;
        this.outputParser = outputParser;
        this.procCreator = procCreator;
    }

    public static SPMMSerializationProvider<String, String> getInstance() {
        return INSTANCE;
    }

    public static <I, O> SPMMSerializationProvider<I, O> getInstance(Function<String, I> inputParser,
                                                                     Function<String, O> outputParser) {
        return getInstance(inputParser, outputParser, new Creator<>());
    }

    public static <I, O> SPMMSerializationProvider<I, O> getInstance(Function<String, I> inputParser,
                                                                     Function<String, O> outputParser,
                                                                     AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> procCreator) {
        return new SPMMSerializationProvider<>(inputParser, outputParser, procCreator);
    }

    @Override
    public void writeModel(OutputStream os, SPMM<?, I, ?, O> model, Alphabet<I> alphabet) {
        SERIALIZER.toJson(SPMMSpecification.fromSPMM(model, alphabet), os);
    }

    @Override
    public InputModelData<I, SPMM<?, I, ?, O>> readModel(InputStream is) {
        return SERIALIZER.fromJson(is).toSPMM(inputParser, outputParser, procCreator);
    }
}
