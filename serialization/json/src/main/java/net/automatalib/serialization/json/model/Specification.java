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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * A markup interface to denote the root-level specifications for which a JSON schema definition can be obtained.
 */
public sealed interface Specification permits DFASpecification,
                                              MealySpecification,
                                              NFASpecification,
                                              OneSEVPASpecification,
                                              SBASpecification,
                                              SPASpecification,
                                              SPMMSpecification {

    /**
     * Returns a JSON schema definition for the given specification.
     *
     * @param clazz
     *         the specification class
     * @param <T>
     *         concrete specification class
     *
     * @return the schema definition
     *
     * @throws IOException
     *         if reading the definition encounters problems
     */
    @SuppressWarnings("nullness") // checked by tests
    static <T extends Specification> String getSchema(Class<T> clazz) throws IOException {
        try (InputStream is = Specification.class.getResourceAsStream(
                "/schemas/" + clazz.getSimpleName() + ".schema.json")) {
            return new String(Objects.requireNonNull(is).readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
