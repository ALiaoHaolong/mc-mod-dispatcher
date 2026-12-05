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

import masecla.modrinth4j.endpoints.project.ModifyProject;
import masecla.modrinth4j.main.ModrinthAPI;

/**
 * Updates the Markdown body of a Modrinth project documentation page.
 */
public abstract class SyncModrinthDocTask extends AbstractSyncModrinthDocTask {

    /**
     * Creates a documentation synchronization task.
     */
    public SyncModrinthDocTask() {
    }

    /**
     * Sends the project modification request and reports the updated project.
     *
     * @param modrinthAPI The Modrinth API client.
     * @param request The project modification request.
     */
    @Override
    void execute(ModrinthAPI modrinthAPI, ModifyProject.ProjectModifications request) {
        // 发送请求
        ModifyProject.ProjectModifications response = modrinthAPI.projects().modify(getProjectId().get(), request).join();
        // 处理响应
        getLogger().lifecycle("Successfully uploaded body to {} ({}).",
                getModrinthProjectInfo(modrinthAPI).getSlug(),
                getModrinthProjectInfo(modrinthAPI).getId());
    }

}
