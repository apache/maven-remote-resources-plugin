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

import java.util.List;

import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.Restriction;
import org.apache.maven.artifact.versioning.VersionRange;
import org.apache.maven.model.Model;
import org.apache.maven.plugin.MojoExecutionException;

final class SupplementSelector {
    private SupplementSelector() {}

    static void validate(Model model) throws MojoExecutionException {
        String version = model.getVersion();
        if (version != null && !version.trim().isEmpty()) {
            try {
                VersionRange.createFromVersionSpec(version);
            } catch (InvalidVersionSpecificationException e) {
                throw new MojoExecutionException("Invalid supplemental version: " + version, e);
            }
        }
    }

    static Model select(List<Model> models, String version) {
        Model selected = null;
        VersionRange selectedRange = null;
        DefaultArtifactVersion actual = new DefaultArtifactVersion(version);
        for (Model model : models) {
            String spec = model.getVersion();
            VersionRange range = null;
            if (spec != null && !spec.trim().isEmpty()) {
                try {
                    range = VersionRange.createFromVersionSpec(spec);
                } catch (InvalidVersionSpecificationException e) {
                    throw new IllegalArgumentException("Invalid supplemental version: " + spec, e);
                }
                boolean matches = range.getRecommendedVersion() != null
                        ? range.getRecommendedVersion().compareTo(actual) == 0
                        : range.containsVersion(actual);
                if (!matches) {
                    continue;
                }
            }
            if (selected == null || moreSpecific(range, selectedRange)) {
                selected = model;
                selectedRange = range;
            }
        }
        return selected;
    }

    private static boolean moreSpecific(VersionRange candidate, VersionRange current) {
        if (candidate == null) {
            return false;
        }
        if (current == null) {
            return true;
        }
        if (candidate.getRecommendedVersion() != null) {
            return current.getRecommendedVersion() == null;
        }
        if (current.getRecommendedVersion() != null
                || candidate.getRestrictions().size() != 1
                || current.getRestrictions().size() != 1) {
            return false;
        }
        Restriction a = candidate.getRestrictions().get(0);
        Restriction b = current.getRestrictions().get(0);
        boolean lower = b.getLowerBound() == null
                || (a.getLowerBound() != null
                        && (a.getLowerBound().compareTo(b.getLowerBound()) > 0
                                || (a.getLowerBound().compareTo(b.getLowerBound()) == 0
                                        && (!a.isLowerBoundInclusive() || b.isLowerBoundInclusive()))));
        boolean upper = b.getUpperBound() == null
                || (a.getUpperBound() != null
                        && (a.getUpperBound().compareTo(b.getUpperBound()) < 0
                                || (a.getUpperBound().compareTo(b.getUpperBound()) == 0
                                        && (!a.isUpperBoundInclusive() || b.isUpperBoundInclusive()))));
        return lower && upper;
    }
}
