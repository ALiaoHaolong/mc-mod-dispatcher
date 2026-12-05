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

import masecla.modrinth4j.endpoints.version.CreateVersion;
import masecla.modrinth4j.main.ModrinthAPI;
import masecla.modrinth4j.model.version.ProjectVersion;

/**
 * Uploads a mod version and its additional files to Modrinth.
 */
public abstract class PublishTask extends AbstractPublishTask {

    /**
     * Creates a version publication task.
     */
    public PublishTask() {
    }

    /**
     * Sends the version creation request and reports the uploaded version.
     *
     * @param modrinthAPI The Modrinth API client.
     * @param request The version creation request.
     */
    @Override
    void execute(ModrinthAPI modrinthAPI, CreateVersion.CreateVersionRequest request) {
        // 发送请求
        ProjectVersion response = modrinthAPI.versions().createProjectVersion(request).join();
        // 处理响应
        getLogger().lifecycle("Successfully uploaded version {} to {} ({}) as version ID {}.",
                response.getVersionNumber(),
                getModrinthProjectInfo(modrinthAPI).getSlug(),
                getModrinthProjectInfo(modrinthAPI).getId(),
                response.getId());
    }

}
