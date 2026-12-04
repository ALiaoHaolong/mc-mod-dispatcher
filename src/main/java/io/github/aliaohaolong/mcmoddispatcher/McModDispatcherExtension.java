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

import org.gradle.api.Action;
import org.gradle.api.Project;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;

import java.util.List;

/**
 * Configures Modrinth publication tasks and provides the version context used to generate them.
 */
public abstract class McModDispatcherExtension {

    private static final String CURRENT_VERSIONS_HINT =
            "mcmod.currentFirstVersion and mcmod.currentGameVersions are not applicable to "
                    + "token, projectId, modrinthDoc, dependencies, or gameVersionGroups. "
                    + "When using them, the value must be wrapped in a provider "
                    + "so it is evaluated while a versioned task is being configured, for example: "
                    + "versionName = provider { \"MyMod ${project.version} for ${mcmod.currentFirstVersion}\" }";

    private final ListProperty<String> currentGameVersions;

    private final Dependencies dependencies;
    private final GameVersionGroups gameVersionGroups;
    private final AdditionalFiles additionalFiles;

    /**
     * Creates a new {@code mcmod} extension.
     *
     * @param project The project that owns the extension.
     */
    public McModDispatcherExtension(Project project) {
        currentGameVersions = project.getObjects().listProperty(String.class);
        dependencies = project.getObjects().newInstance(Dependencies.class);
        gameVersionGroups = project.getObjects().newInstance(GameVersionGroups.class);
        additionalFiles = project.getObjects().newInstance(AdditionalFiles.class);
        // 配置默认值
        getToken().convention(project.getProviders().environmentVariable("MODRINTH_TOKEN"));
        getChangelog().convention("");
        getVersionType().convention("release");
        getFeatured().convention(false);
    }

    /**
     * Sets the version group used while a generated task is being configured.
     *
     * @param currentGameVersions The current version group.
     */
    void setCurrentGameVersions(List<String> currentGameVersions) {
        this.currentGameVersions.set(currentGameVersions);
    }

    /**
     * Gets the first Minecraft version in the version group currently being configured.
     *
     * <p>This value is available only while a versioned publication or validation task is being configured.
     * It cannot be used for {@code token}, {@code projectId}, {@code modrinthDoc}, {@code dependencies}, or
     * {@code gameVersionGroups}, because those settings are not associated with a version group.</p>
     *
     * <p>Version-dependent settings must be wrapped in a provider so that they are evaluated during task generation.
     * For example:</p>
     *
     * <pre>{@code
     * versionName = provider {
     *     "MyMod ${project.version} for ${mcmod.currentFirstVersion}"
     * }
     * }</pre>
     *
     * @return The first Minecraft version in the current version group.
     * @throws IllegalStateException If no compatible versioned task is currently being configured.
     */
    public String getCurrentFirstVersion() {
        List<String> currentGameVersionsAsList = currentGameVersions.get();
        if (currentGameVersionsAsList.isEmpty())
            throw new IllegalStateException(CURRENT_VERSIONS_HINT);
        return currentGameVersionsAsList.getFirst();
    }

    /**
     * Gets all Minecraft versions in the version group currently being configured.
     *
     * <p>Like {@link #getCurrentFirstVersion()}, this value is available only while a versioned
     * publication or validation task is being configured. It cannot be used for {@code token},
     * {@code projectId}, {@code modrinthDoc}, {@code dependencies}, or {@code gameVersionGroups}.</p>
     *
     * <p>Settings that depend on these versions must be wrapped in a provider. For example:</p>
     *
     * <pre>{@code
     * versionNumber = provider {
     *     "${project.version}-mc${mcmod.currentGameVersions[0]}"
     * }
     * }</pre>
     *
     * @return The Minecraft versions in the current version group.
     * @throws IllegalStateException If no compatible versioned task is currently being configured.
     */
    public List<String> getCurrentGameVersions() {
        List<String> currentGameVersionsAsList = currentGameVersions.get();
        if (currentGameVersionsAsList.isEmpty())
            throw new IllegalStateException(CURRENT_VERSIONS_HINT);
        return currentGameVersionsAsList;
    }

    /**
     * Configures the mod dependencies.
     *
     * @param action The dependency configuration action.
     */
    public void dependencies(Action<? super Dependencies> action) {
        action.execute(getDependencies());
    }

    /**
     * Configures the Minecraft version groups.
     *
     * @param action The version group configuration action.
     */
    public void gameVersionGroups(Action<? super GameVersionGroups> action) {
        action.execute(getGameVersionGroups());
    }

    /**
     * Configures additional files to upload with the mod.
     *
     * @param action The additional file configuration action.
     */
    public void additionalFiles(Action<? super AdditionalFiles> action) {
        action.execute(getAdditionalFiles());
    }

    /**
     * Gets the Modrinth access token, defaulting to the {@code MODRINTH_TOKEN} environment variable.
     *
     * @return The Modrinth access token.
     */
    public abstract Property<String> getToken();

    /**
     * Gets the Modrinth project identifier.
     *
     * @return The Modrinth project identifier.
     */
    public abstract Property<String> getProjectId();

    /**
     * Gets the display name of the published version.
     *
     * @return The version name.
     */
    public abstract Property<CharSequence> getVersionName();

    /**
     * Gets the version number shown on Modrinth.
     *
     * @return The version number.
     */
    public abstract Property<CharSequence> getVersionNumber();

    /**
     * Gets the changelog text of the published version.
     *
     * @return The changelog text.
     */
    public abstract Property<CharSequence> getChangelog();

    /**
     * Gets the dependency configuration.
     *
     * @return The mod dependencies.
     */
    public Dependencies getDependencies() {
        return dependencies;
    }

    /**
     * Gets the Minecraft version group configuration.
     *
     * @return The game version groups.
     */
    public GameVersionGroups getGameVersionGroups() {
        return gameVersionGroups;
    }

    /**
     * Gets the Modrinth version type.
     *
     * @return The version type name.
     */
    public abstract Property<String> getVersionType();

    /**
     * Gets the mod loaders supported by the published version.
     *
     * @return The supported loaders.
     */
    public abstract ListProperty<String> getLoaders();

    /**
     * Gets whether the published version is featured.
     *
     * @return Whether the version is featured.
     */
    public abstract Property<Boolean> getFeatured();

    /**
     * Gets the primary mod file to upload.
     *
     * @return The primary mod file.
     */
    public abstract RegularFileProperty getPrimaryFile();

    /**
     * Gets the additional file configuration.
     *
     * @return The additional files to upload.
     */
    public AdditionalFiles getAdditionalFiles() {
        return additionalFiles;
    }

    /**
     * Gets the Markdown body of the Modrinth project documentation.
     *
     * @return The Modrinth documentation body.
     */
    public abstract Property<String> getModrinthDoc();

}
