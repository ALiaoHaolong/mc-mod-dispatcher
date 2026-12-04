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

import org.gradle.api.file.RegularFile;
import org.gradle.api.provider.Provider;
import org.gradle.api.provider.ProviderFactory;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines additional files to upload alongside the primary mod file.
 */
public class AdditionalFiles {

    private record InternalAdditionalFile(AdditionalFileType type, Provider<RegularFile> file) {
    }

    private final List<InternalAdditionalFile> internalAdditionalFiles;
    private final ProviderFactory providerFactory;

    /**
     * Creates a new additional files configuration.
     *
     * @param providerFactory The factory used to wrap directly supplied files in providers.
     */
    @Inject
    public AdditionalFiles(ProviderFactory providerFactory) {
        this.internalAdditionalFiles = new ArrayList<>();
        this.providerFactory = providerFactory;
    }

    /**
     * Resolves all configured additional files.
     *
     * @return The additional files with their providers evaluated.
     */
    public List<AdditionalFile> resolveAll() {
        return internalAdditionalFiles.stream()
                .map(i -> new AdditionalFile(i.type, i.file.get()))
                .toList();
    }

    /**
     * Adds a sources JAR file.
     *
     * @param file The sources JAR file.
     */
    public void sourcesJar(final RegularFile file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.SOURCES_JAR, providerFactory.provider(() -> file)));
    }

    /**
     * Adds a sources JAR file from a provider.
     *
     * @param file The provider of the sources JAR file.
     */
    public void sourcesJar(final Provider<RegularFile> file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.SOURCES_JAR, file));
    }

    /**
     * Adds a development JAR file.
     *
     * @param file The development JAR file.
     */
    public void devJar(final RegularFile file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.DEV_JAR, providerFactory.provider(() -> file)));
    }

    /**
     * Adds a development JAR file from a provider.
     *
     * @param file The provider of the development JAR file.
     */
    public void devJar(final Provider<RegularFile> file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.DEV_JAR, file));
    }

    /**
     * Adds a Javadoc JAR file.
     *
     * @param file The Javadoc JAR file.
     */
    public void javadocJar(final RegularFile file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.JAVADOC_JAR, providerFactory.provider(() -> file)));
    }

    /**
     * Adds a Javadoc JAR file from a provider.
     *
     * @param file The provider of the Javadoc JAR file.
     */
    public void javadocJar(final Provider<RegularFile> file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.JAVADOC_JAR, file));
    }

    /**
     * Adds a signature file.
     *
     * @param file The signature file.
     */
    public void signature(final RegularFile file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.SIGNATURE, providerFactory.provider(() -> file)));
    }

    /**
     * Adds a signature file from a provider.
     *
     * @param file The provider of the signature file.
     */
    public void signature(final Provider<RegularFile> file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.SIGNATURE, file));
    }

    /**
     * Adds another file without a Modrinth-specific file type.
     *
     * @param file The additional file.
     */
    public void other(final RegularFile file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.OTHER, providerFactory.provider(() -> file)));
    }

    /**
     * Adds another file without a Modrinth-specific file type from a provider.
     *
     * @param file The provider of the additional file.
     */
    public void other(final Provider<RegularFile> file) {
        internalAdditionalFiles.add(new InternalAdditionalFile(AdditionalFileType.OTHER, file));
    }

}
