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

package io.github.aliaohaolong.mcmoddispatcher.task;

import io.github.aliaohaolong.mcmoddispatcher.AdditionalFile;
import io.github.aliaohaolong.mcmoddispatcher.Dependency;
import io.github.aliaohaolong.mcmoddispatcher.McModDispatcherExtension;
import masecla.modrinth4j.endpoints.version.CreateVersion;
import masecla.modrinth4j.main.ModrinthAPI;
import masecla.modrinth4j.model.version.ProjectVersion;
import org.gradle.api.Project;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared inputs and request construction for Modrinth version validation and publication tasks.
 */
public abstract class AbstractPublishTask extends AbstractTask<CreateVersion.CreateVersionRequest> {

    /**
     * Creates a base version publication task.
     */
    public AbstractPublishTask() {
    }

    // -------------------- inputs and outputs --------------------

    /**
     * Gets the display name of the version.
     *
     * @return The version name.
     */
    @Input
    public abstract Property<String> getVersionName();

    /**
     * Gets the version number shown on Modrinth.
     *
     * @return The version number.
     */
    @Input
    public abstract Property<String> getVersionNumber();

    /**
     * Gets the changelog text of the version.
     *
     * @return The changelog text.
     */
    @Input
    public abstract Property<String> getChangelog();

    /**
     * Gets the dependencies of the mod.
     *
     * @return The mod dependencies.
     */
    @Input
    public abstract ListProperty<Dependency> getDependencies();

    /**
     * Gets the Minecraft versions supported by this publication.
     *
     * @return The supported Minecraft versions.
     */
    @Input
    public abstract ListProperty<String> getGameVersions();

    /**
     * Gets the Modrinth version type.
     *
     * @return The version type.
     */
    @Input
    public abstract Property<ProjectVersion.VersionType> getVersionType();

    /**
     * Gets the mod loaders supported by this publication.
     *
     * @return The supported loaders.
     */
    @Input
    public abstract ListProperty<String> getLoaders();

    /**
     * Gets whether the version is featured.
     *
     * @return Whether the version is featured.
     */
    @Input
    public abstract Property<Boolean> getFeatured();

    /**
     * Gets the primary mod file to upload.
     *
     * @return The primary mod file.
     */
    @InputFile
    public abstract RegularFileProperty getPrimaryFile();

    /**
     * Gets the additional files to upload with the mod.
     *
     * @return The additional files.
     */
    @Input
    public abstract ListProperty<AdditionalFile> getAdditionalFiles();

    // -------------------- inject config --------------------

    /**
     * Injects the version publication configuration into this task.
     *
     * @param project The project that owns the task.
     * @param ext The {@code mcmod} extension.
     */
    @Override
    public void injectConfig(Project project, McModDispatcherExtension ext) {
        super.injectConfig(project, ext);
        getVersionName().convention(ext.getVersionName().get().toString());
        getVersionNumber().convention(ext.getVersionNumber().get().toString());
        getChangelog().convention(ext.getChangelog().get().toString());
        getDependencies().convention(ext.getDependencies().getDependencies());
        getGameVersions().convention(ext.getCurrentGameVersions());
        getVersionType().convention(ProjectVersion.VersionType.valueOf(ext.getVersionType().get().toUpperCase(Locale.ROOT)));
        getLoaders().convention(ext.getLoaders().get());
        getFeatured().convention(ext.getFeatured().get());
        getPrimaryFile().convention(ext.getPrimaryFile().get());
        getAdditionalFiles().convention(ext.getAdditionalFiles().resolveAll());
    }

    // -------------------- task action --------------------

    /**
     * Builds a Modrinth version creation request.
     *
     * @param modrinthAPI The Modrinth API client used to resolve dependencies.
     * @return The version creation request.
     */
    @Override
    CreateVersion.CreateVersionRequest buildRequest(ModrinthAPI modrinthAPI) {
        return CreateVersion.CreateVersionRequest.builder()
                .name(getVersionName().get())
                .versionNumber(getVersionNumber().get())
                .changelog(getChangelog().get().replace("\r\n", "\n"))
                .dependencies(getDependencies().get().stream().map(d -> d.toProjectDependency(modrinthAPI)).toList())
                .gameVersions(getGameVersions().get())
                .versionType(getVersionType().get())
                .loaders(getLoaders().get())
                .featured(getFeatured().get())
                .projectId(getProjectId().get())
                .files(mergeFiles(getPrimaryFile().get().getAsFile(), getAdditionalFiles().get()))
                .build();
    }

    /**
     * Combines the primary and additional files into the map expected by Modrinth4J.
     *
     * @param primaryFile The primary mod file.
     * @param additionalFiles The additional files.
     * @return A map from files to their Modrinth file type labels.
     */
    private Map<File, String> mergeFiles(File primaryFile, List<AdditionalFile> additionalFiles) {
        Map<File, String> map = new LinkedHashMap<>();
        map.put(primaryFile, "primary");
        additionalFiles.forEach(additionalFile ->
                map.put(additionalFile.file().getAsFile(), additionalFile.type().toString())
        );
        return map;
    }

}
