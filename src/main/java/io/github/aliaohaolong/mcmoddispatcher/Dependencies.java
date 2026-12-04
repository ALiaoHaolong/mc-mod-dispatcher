/*
 * Copyright 2026 廖浩龙
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aliaohaolong.mcmoddispatcher;

import masecla.modrinth4j.model.version.ProjectVersion.ProjectDependencyType;
import org.gradle.api.provider.ListProperty;

/**
 * Provides a DSL for declaring the dependencies of a mod on Modrinth.
 */
public abstract class Dependencies {

    /**
     * Creates an empty dependency configuration.
     */
    public Dependencies() {
    }

    /**
     * Gets the configured dependencies.
     *
     * @return The managed list of dependencies.
     */
    public abstract ListProperty<Dependency> getDependencies();

    /**
     * Adds a required dependency without a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     */
    public void required(final String projectIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.REQUIRED, projectIdOrSlug));
    }

    /**
     * Adds an optional dependency without a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     */
    public void optional(final String projectIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.OPTIONAL, projectIdOrSlug));
    }

    /**
     * Adds an incompatible dependency without a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     */
    public void incompatible(final String projectIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.INCOMPATIBLE, projectIdOrSlug));
    }

    /**
     * Adds an embedded dependency without a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     */
    public void embedded(final String projectIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.EMBEDDED, projectIdOrSlug));
    }

    /**
     * Adds a required dependency for a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     * @param versionIdOrSlug The version ID or slug of the dependency.
     */
    public void required(final String projectIdOrSlug, final String versionIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.REQUIRED, projectIdOrSlug, versionIdOrSlug));
    }

    /**
     * Adds an optional dependency for a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     * @param versionIdOrSlug The version ID or slug of the dependency.
     */
    public void optional(final String projectIdOrSlug, final String versionIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.OPTIONAL, projectIdOrSlug, versionIdOrSlug));
    }

    /**
     * Adds an incompatible dependency for a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     * @param versionIdOrSlug The version ID or slug of the dependency.
     */
    public void incompatible(final String projectIdOrSlug, final String versionIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.INCOMPATIBLE, projectIdOrSlug, versionIdOrSlug));
    }

    /**
     * Adds an embedded dependency for a specific version.
     *
     * @param projectIdOrSlug The project ID or slug of the dependency.
     * @param versionIdOrSlug The version ID or slug of the dependency.
     */
    public void embedded(final String projectIdOrSlug, final String versionIdOrSlug) {
        getDependencies().add(new Dependency(ProjectDependencyType.EMBEDDED, projectIdOrSlug, versionIdOrSlug));
    }

}
