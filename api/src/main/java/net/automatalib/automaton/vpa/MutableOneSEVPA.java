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
package net.automatalib.automaton.vpa;

import java.util.Objects;

public interface MutableOneSEVPA<L, I> extends OneSEVPA<L, I>, MutableSEVPA<L, I> {

    @Override
    default void setModuleEntry(I callSymbol, L loc) {
        if (!getInputAlphabet().isCallSymbol(callSymbol)) {
            throw new IllegalArgumentException("Cannot set module entry for non-call symbols");
        }

        if (!Objects.equals(loc, getInitialState())) {
            throw new IllegalArgumentException("For OneSEVPAs, the module entry must always be the initial state");
        }
    }
}
