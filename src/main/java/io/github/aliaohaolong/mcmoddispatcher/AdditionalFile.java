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

/**
 * Represents an additional file to upload alongside the primary mod file.
 *
 * @param type The type of the additional file on Modrinth.
 * @param file The resolved regular file to upload.
 */
public record AdditionalFile(AdditionalFileType type, RegularFile file) {

}
