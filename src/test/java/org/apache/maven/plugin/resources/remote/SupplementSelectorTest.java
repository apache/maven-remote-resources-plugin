/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugin.resources.remote;

import java.util.Arrays;

import org.apache.maven.model.Model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class SupplementSelectorTest {
    @Test
    void selectsMostSpecificMatchingVersion() throws Exception {
        Model fallback = model(null);
        Model range = model("[1,3)");
        Model narrower = model("[1,2)");
        Model exact = model("1.5");
        assertSame(exact, SupplementSelector.select(Arrays.asList(fallback, range, narrower, exact), "1.5"));
        assertSame(narrower, SupplementSelector.select(Arrays.asList(narrower, range, fallback), "1.7"));
        assertSame(range, SupplementSelector.select(Arrays.asList(fallback, range, narrower), "2.5"));
        assertSame(fallback, SupplementSelector.select(Arrays.asList(range, fallback), "3.0"));
    }

    private static Model model(String version) {
        Model model = new Model();
        model.setVersion(version);
        return model;
    }
}
