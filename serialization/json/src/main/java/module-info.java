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

import io.avaje.jsonb.spi.JsonbExtension;
import net.automatalib.serialization.json.model.Specification;
import net.automatalib.serialization.json.model.jsonb.GeneratedJsonComponent;

/**
 * This module contains (de-) serializers for the JSON format. JSON schema definitions for various formalisms can be
 * obtained from the {@link Specification#getSchema(Class)} factory.
 * <p>
 * This module is provided by the following Maven dependency:
 * <pre>
 * &lt;dependency&gt;
 *   &lt;groupId&gt;net.automatalib&lt;/groupId&gt;
 *   &lt;artifactId&gt;automata-serialization-json&lt;/artifactId&gt;
 *   &lt;version&gt;${version}&lt;/version&gt;
 * &lt;/dependency&gt;
 * </pre>
 */
open module net.automatalib.serialization.json {

    requires net.automatalib.api;
    requires net.automatalib.common.util;
    requires net.automatalib.core;
    requires io.avaje.jsonb;

    requires static org.checkerframework.checker.qual;

    exports net.automatalib.serialization.json;
    exports net.automatalib.serialization.json.model;
    exports net.automatalib.serialization.json.model.input;
    exports net.automatalib.serialization.json.model.structure;
    exports net.automatalib.serialization.json.model.transition;
    exports net.automatalib.serialization.json.util;

    provides JsonbExtension with GeneratedJsonComponent;
}
