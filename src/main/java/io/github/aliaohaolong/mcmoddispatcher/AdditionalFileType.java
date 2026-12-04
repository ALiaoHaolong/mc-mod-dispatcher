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

import com.google.gson.annotations.SerializedName;

import java.util.Locale;

/**
 * Defines the Modrinth file types available for additional upload files.
 */
public enum AdditionalFileType {

    /**
     * Another additional file without a Modrinth-specific file type.
     */
    @SerializedName("")
    OTHER,

    /**
     * A sources JAR file.
     */
    @SerializedName("sources-jar")
    SOURCES_JAR,

    /**
     * A development JAR file.
     */
    @SerializedName("dev-jar")
    DEV_JAR,

    /**
     * A Javadoc JAR file.
     */
    @SerializedName("javadoc-jar")
    JAVADOC_JAR,

    /**
     * A signature file.
     */
    @SerializedName("signature")
    SIGNATURE;

    /**
     * Returns the Modrinth file type value.
     *
     * @return The lowercase file type value, or {@code null} for {@link #OTHER}.
     */
    @Override
    public String toString() {
        if (this == OTHER) {
            return null;
        } else {
            return this.name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }
}
