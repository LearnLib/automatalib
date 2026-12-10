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
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.MutableMealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy.Creator;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.serialization.json.util.Util;

/**
 * A joint {@link InputModelSerializer} and {@link InputModelDeserializer} for JSON-based serialization of
 * {@link MealyMachine}s.
 *
 * @param <I>
 *         input symbol type
 * @param <O>
 *         output symbol type
 */
// technically not a singleton but "getInstance" still describes the functionality best
@SuppressWarnings({"PMD.SingletonClassReturningNewInstance", "PMD.SingleMethodSingleton"})
public final class MealySerializationProvider<I, O> implements InputModelSerializer<I, MealyMachine<?, I, ?, O>>,
                                                               InputModelDeserializer<I, MealyMachine<?, I, ?, O>> {

    private static final MealySerializationProvider<String, String> INSTANCE =
            getInstance(Function.identity(), Function.identity());
    private static final JsonType<MealySpecification> SERIALIZER = Util.JSONB.type(MealySpecification.class);

    private final Function<String, I> inputParser;
    private final Function<String, O> outputParser;
    private final AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator;

    private MealySerializationProvider(Function<String, I> inputParser,
                                       Function<String, O> outputParser,
                                       AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator) {
        this.inputParser = inputParser;
        this.outputParser = outputParser;
        this.creator = creator;
    }

    public static MealySerializationProvider<String, String> getInstance() {
        return INSTANCE;
    }

    public static <I, O> MealySerializationProvider<I, O> getInstance(Function<String, I> inputParser,
                                                                      Function<String, O> outputParser) {
        return getInstance(inputParser, outputParser, new Creator<>());
    }

    public static <I, O> MealySerializationProvider<I, O> getInstance(Function<String, I> inputParser,
                                                                      Function<String, O> outputParser,
                                                                      AutomatonCreator<? extends MutableMealyMachine<?, I, ?, O>, I> creator) {
        return new MealySerializationProvider<>(inputParser, outputParser, creator);
    }

    @Override
    public void writeModel(OutputStream os, MealyMachine<?, I, ?, O> model, Alphabet<I> alphabet) {
        SERIALIZER.toJson(MealySpecification.fromMealy(model, alphabet), os);
    }

    @Override
    public InputModelData<I, MealyMachine<?, I, ?, O>> readModel(InputStream is) {
        return SERIALIZER.fromJson(is).toMealy(inputParser, outputParser, creator);
    }
}
