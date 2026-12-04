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

import org.gradle.api.provider.ListProperty;

import java.util.List;

/**
 * Defines groups of Minecraft versions to publish together.
 */
public abstract class GameVersionGroups {

    /**
     * Creates a game version group configuration.
     */
    public GameVersionGroups() {
    }

    /**
     * Gets the managed list of configured game version groups.
     *
     * @return The managed list of game version groups.
     */
    public abstract ListProperty<List<String>> getGameVersionGroups();

    /**
     * Adds a group of Minecraft versions to publish together.
     * The first version is used in the names of the generated tasks.
     *
     * @param gameVersions The Minecraft versions in the group.
     */
    public void gameVersions(String... gameVersions) {
        getGameVersionGroups().add(List.of(gameVersions));
    }

}
