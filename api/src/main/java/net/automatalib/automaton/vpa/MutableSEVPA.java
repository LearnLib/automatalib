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

import net.automatalib.automaton.MutableAutomaton;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A mutable refinement of a {@link SEVPA}. This class (currently) does not extend {@link MutableAutomaton} because
 * there exist certain restrictions on {@link SEVPA}s (e.g., the nullability of initial states) that conflict with
 * regular mutable automata.
 *
 * @param <L>
 *         location type
 * @param <I>
 *         input symbol type
 */
public interface MutableSEVPA<L, I> extends SEVPA<L, I> {

    void setModuleEntry(I callSymbol, L loc);

    void setReturnSuccessor(L loc, I retSym, int stackSym, @Nullable L succ);

    void setInternalSuccessor(L loc, I intSym, @Nullable L succ);

    L addState(boolean accepting);

    void setAccepting(L loc, boolean accepting);

    void setInitialState(L loc);

    default L addInitialState(boolean accepting) {
        L init = addState(accepting);
        setInitialState(init);
        return init;
    }

}
