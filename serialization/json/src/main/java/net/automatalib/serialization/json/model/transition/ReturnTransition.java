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
package net.automatalib.serialization.json.model.transition;

import io.avaje.jsonb.Json;
import net.automatalib.automaton.vpa.OneSEVPA;

/**
 * A record for describing a return transition in a {@link OneSEVPA}.
 *
 * @param src
 *         the source state label
 * @param in
 *         the input label
 * @param callLoc
 *         the call location of the (pseudo) top-of-stack symbol
 * @param callSym
 *         the call symbol of the (pseudo) top-of-stack symbol
 * @param tgt
 *         the target state label
 */
@Json
public record ReturnTransition(String src, String in, String callLoc, String callSym, String tgt) {}
