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

import io.github.aliaohaolong.mcmoddispatcher.task.*;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.work.DisableCachingByDefault;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Registers the {@code mcmod} extension and the Modrinth validation and publication tasks.
 */
@DisableCachingByDefault
public class McModDispatcherPlugin implements Plugin<Project> {

    /**
     * Creates the mc-mod-dispatcher plugin.
     */
    public McModDispatcherPlugin() {
    }

    /**
     * Applies the mc-mod-dispatcher plugin to the given project.
     *
     * @param project The project to configure.
     */
    @Override
    public void apply(@NonNull Project project) {
        // 注册 Extension (扩展)
        McModDispatcherExtension ext = project.getExtensions().create("mcmod", McModDispatcherExtension.class, project);

        // 延迟注册任务
        project.afterEvaluate(p -> {

            for (List<String> gameVersions: ext.getGameVersionGroups().getGameVersionGroups().get()) {
                String firstVersion = gameVersions.getFirst();
                // 注册 validate-<firstVersion> 任务
                project.getTasks().register("validate-" + firstVersion, ValidatePublishTask.class, task -> {
                    task.setGroup("publishing");
                    task.setDescription("Validate project for Minecraft " + firstVersion);
                    ext.setCurrentGameVersions(gameVersions);
                    task.injectConfig(project, ext);
                    ext.setCurrentGameVersions(List.of());
                });
                // 注册 publish-<firstVersion> 任务
                project.getTasks().register("publish-" + firstVersion, PublishTask.class, task -> {
                    task.setGroup("publishing");
                    task.setDescription("Upload project to Modrinth for Minecraft " + firstVersion);
                    task.dependsOn("validate-" + firstVersion);
                    ext.setCurrentGameVersions(gameVersions);
                    task.injectConfig(project, ext);
                    ext.setCurrentGameVersions(List.of());
                });
            }

            // 注册 validate-modrinthDoc 任务
            project.getTasks().register("validate-modrinthDoc", ValidateSyncModrinthDocTask.class, task -> {
                task.setGroup("publishing");
                task.setDescription("Validate document for Modrinth");
                task.injectConfig(project, ext);
            });
            // 注册 sync-modrinthDoc 任务
            project.getTasks().register("sync-modrinthDoc", SyncModrinthDocTask.class, task -> {
                task.setGroup("publishing");
                task.setDescription("Upload document to Modrinth");
                task.dependsOn("validate-modrinthDoc");
                task.injectConfig(project, ext);
            });

        });
    }

}
