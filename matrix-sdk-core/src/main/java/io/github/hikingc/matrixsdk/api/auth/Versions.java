/*
 * Copyright 2026 hikingc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.hikingc.matrixsdk.api.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;

/// Represents the versions and unstable features supported by a server.
///
/// @param unstableFeatures experimental features the server supports. Features not listed here, or
///   the lack of this property all together, indicate that a feature is not supported.
/// @param versions the supported versions.
public record Versions(
    Map<String, Boolean> unstableFeatures,
    @NonNull @JsonProperty(required = true) List<String> versions) {
  public Versions {
    if (unstableFeatures != null) unstableFeatures = Map.copyOf(unstableFeatures);
  }
}
