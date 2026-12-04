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

import com.google.gson.*;
import masecla.modrinth4j.endpoints.version.CreateVersion;
import masecla.modrinth4j.main.ModrinthAPI;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.options.Option;

/**
 * Validates a Modrinth version upload without sending the request.
 */
public abstract class ValidatePublishTask extends AbstractPublishTask {

    private boolean printRequest;

    /**
     * Creates a version validation task.
     */
    public ValidatePublishTask() {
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
     * @param request The version creation request to validate.
     */
    @Override
    void execute(ModrinthAPI modrinthAPI, CreateVersion.CreateVersionRequest request) {
        if (isPrintRequest())
            getLogger().lifecycle("Request payload:\n{}", toJson(request));
    }

    private String toJson(CreateVersion.CreateVersionRequest request) {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .create();
        return toJson(gson, request);
    }

    private String toJson(Gson gson, CreateVersion.CreateVersionRequest request) {
        // 将请求转换为 JSON 对象
        JsonObject jsonObject = gson.toJsonTree(request).getAsJsonObject();
        // 补充 primary_file 参数（受 CreateVersion 实现影响，primary_file 参数不会自动序列化到 JSON 中）
        // copy from masecla.modrinth4j.endpoints.version.CreateVersion#sendRequest
        if (request.getFileNames().size() > 1) {
            String primaryFile = request.getPrimaryFile();
            if (primaryFile == null || primaryFile.isEmpty()) {
                primaryFile = request.getFileNames().getFirst();
            }
            jsonObject.addProperty("primary_file", primaryFile);
        }
        // 补充 file_parts 参数（受 CreateVersion 实现影响，file_parts 参数不会自动序列化到 JSON 中）
        // copy from masecla.modrinth4j.endpoints.version.CreateVersion#sendRequest
        JsonArray array = new JsonArray();
        for (String filename : request.getFileNames()) {
            array.add(filename);
        }
        jsonObject.add("file_parts", array);
        // 返回 JSON 字符串
        return gson.toJson(jsonObject);
    }

}
