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

import io.github.aliaohaolong.mcmoddispatcher.McModDispatcherExtension;
import masecla.modrinth4j.endpoints.project.ModifyProject;
import masecla.modrinth4j.main.ModrinthAPI;
import org.gradle.api.Project;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;

/**
 * Shared configuration and request construction for Modrinth documentation tasks.
 */
public abstract class AbstractSyncModrinthDocTask extends AbstractTask<ModifyProject.ProjectModifications> {

    /**
     * Creates a base Modrinth documentation task.
     */
    public AbstractSyncModrinthDocTask() {
    }

    // -------------------- inputs and outputs --------------------

    /**
     * Gets the Markdown body of the Modrinth project documentation.
     *
     * @return The documentation body.
     */
    @Input
    public abstract Property<String> getModrinthDoc();

    // -------------------- inject config --------------------

    /**
     * Injects the documentation configuration into this task.
     *
     * @param project The project that owns the task.
     * @param ext The {@code mcmod} extension.
     */
    @Override
    public void injectConfig(Project project, McModDispatcherExtension ext) {
        super.injectConfig(project, ext);
        getModrinthDoc().convention(ext.getModrinthDoc());
    }

    // -------------------- task action --------------------

    /**
     * Builds a request to replace the Modrinth project documentation body.
     *
     * @param modrinthAPI The Modrinth API client.
     * @return The project modification request.
     */
    @Override
    ModifyProject.ProjectModifications buildRequest(ModrinthAPI modrinthAPI) {
        return ModifyProject.ProjectModifications.builder()
                .body(getModrinthDoc().get().replace("\r\n", "\n"))
                .build();
    }

}
