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
package net.automatalib.serialization.json.model.input;

import java.util.List;
import java.util.function.Function;

import io.avaje.jsonb.Json;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.serialization.json.util.Util;

/**
 * A record for describing a {@link VPAlphabet}, encompassing internal alphabet symbols, call alphabet symbols, and
 * return symbols.
 *
 * @param internalSymbols
 *         the symbols of the internal alphabet
 * @param callSymbols
 *         the symbols of the call alphabet
 * @param returnSymbols
 *         the symbols of the return alphabet
 */
@Json
public record VPAInputs(List<String> internalSymbols, List<String> callSymbols, List<String> returnSymbols) {

    public <I> VPAInputs(VPAlphabet<I> alphabet) {
        this(Util.extractAlphabet(alphabet.getInternalAlphabet()),
             Util.extractAlphabet(alphabet.getCallAlphabet()),
             Util.extractAlphabet(alphabet.getReturnAlphabet()));
    }

    public VPAlphabet<String> toAlphabet() {
        return new DefaultVPAlphabet<>(Alphabets.fromCollection(internalSymbols),
                                       Alphabets.fromCollection(callSymbols),
                                       Alphabets.fromCollection(returnSymbols));
    }

    public <I> VPAlphabet<I> toAlphabet(Function<String, I> parser) {
        return new DefaultVPAlphabet<>(Util.buildAlphabet(internalSymbols, parser),
                                       Util.buildAlphabet(callSymbols, parser),
                                       Util.buildAlphabet(returnSymbols, parser));
    }

}
