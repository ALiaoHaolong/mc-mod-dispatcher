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
import io.github.aliaohaolong.mcmoddispatcher.McModDispatcherPlugin;
import masecla.modrinth4j.client.agent.UserAgent;
import masecla.modrinth4j.main.ModrinthAPI;
import masecla.modrinth4j.model.project.Project;
import org.gradle.api.DefaultTask;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;

/**
 * Base class for tasks that communicate with Modrinth.
 *
 * @param <T> The request type built by the task.
 */
public abstract class AbstractTask<T> extends DefaultTask {

    private Project modrinthProjectInfo;

    /**
     * Creates a base Modrinth task.
     */
    public AbstractTask() {
    }

    /**
     * Gets the Modrinth project information loaded during task execution.
     *
     * @param modrinthAPI The Modrinth API client.
     * @return The Modrinth project information, or {@code null} before execution.
     */
    @Internal
    public Project getModrinthProjectInfo(ModrinthAPI modrinthAPI) {
        if (modrinthProjectInfo == null)
            modrinthProjectInfo = modrinthAPI.projects().get(getProjectId().get()).join();
        return modrinthProjectInfo;
    }

    // -------------------- inputs and outputs --------------------

    /**
     * Gets the Modrinth access token.
     *
     * @return The Modrinth access token.
     */
    @Input
    public abstract Property<String> getToken();

    /**
     * Gets the Modrinth project identifier.
     *
     * @return The Modrinth project identifier.
     */
    @Input
    public abstract Property<String> getProjectId();

    // -------------------- inject config --------------------

    /**
     * Injects the shared Modrinth configuration into this task.
     *
     * @param project The project that owns the task.
     * @param ext The {@code mcmod} extension.
     */
    public void injectConfig(org.gradle.api.Project project, McModDispatcherExtension ext) {
        getToken().convention(ext.getToken());
        getProjectId().convention(ext.getProjectId());
    }

    // -------------------- task action --------------------

    /**
     * Creates the API client, builds the request, and executes the task.
     */
    @TaskAction
    public void run() {
        // 创建代理，参考 https://docs.modrinth.com/api/ 中 User Agents 一段进行设置
        UserAgent userAgent = UserAgent.builder()
                .projectName("mc-mod-dispatcher") // 本项目名
                .authorUsername("aliaohaolong") // 本项目作者
                .projectVersion(McModDispatcherPlugin.class.getPackage().getImplementationVersion()) // 本项目版本
                .contact("github.com/ALiaoHaolong/mc-mod-dispatcher") // 联系方式
                .build();
        // 创建 Modrinth API
        ModrinthAPI modrinthAPI = ModrinthAPI.rateLimited(userAgent, getToken().get());
        // 构建请求
        T request = buildRequest(modrinthAPI);
        // 执行
        execute(modrinthAPI, request);
    }

    /**
     * Builds the Modrinth request for this task.
     *
     * @param modrinthAPI The Modrinth API client.
     * @return The constructed request.
     */
    abstract T buildRequest(ModrinthAPI modrinthAPI);

    /**
     * Executes the task with the constructed request.
     *
     * @param modrinthAPI The Modrinth API client.
     * @param request The constructed request.
     */
    abstract void execute(ModrinthAPI modrinthAPI, T request);

}
