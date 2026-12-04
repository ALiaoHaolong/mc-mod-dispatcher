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

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import masecla.modrinth4j.endpoints.project.ModifyProject;
import masecla.modrinth4j.main.ModrinthAPI;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.options.Option;

/**
 * Validates a Modrinth documentation update without sending the request.
 */
public abstract class ValidateSyncModrinthDocTask extends AbstractSyncModrinthDocTask {

    private boolean printRequest;

    /**
     * Creates a documentation validation task.
     */
    public ValidateSyncModrinthDocTask() {
    }

    /**
     * Gets whether the request payload should be printed.
     *
     * @return Whether to print the request payload.
     */
    @Internal
    public boolean isPrintRequest() {
        return printRequest;
    }

    /**
     * Sets whether the request payload should be printed.
     *
     * @param printRequest Whether to print the request payload.
     */
    @Option(option = "print-request", description = "Build and print the request payload as JSON.")
    public void setPrintRequest(boolean printRequest) {
        this.printRequest = printRequest;
    }

    /**
     * Validates the request and optionally prints its JSON representation.
     *
     * @param modrinthAPI The Modrinth API client.
     * @param request The project modification request to validate.
     */
    @Override
    void execute(ModrinthAPI modrinthAPI, ModifyProject.ProjectModifications request) {
        if (isPrintRequest())
            getLogger().lifecycle("Request payload:\n{}", toJson(request));
    }

    private String toJson(ModifyProject.ProjectModifications request) {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .create();
        return gson.toJson(request);
    }

}
