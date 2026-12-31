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
package io.github.hikingc.matrixsdk.api.userdata;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/// All key parameters of a user's profile. The server might respond with additional profile
/// fields which will be deserialized in the additionalFields map.
///
/// @param avatarUrl        the user’s avatar URL if they have set one, otherwise not present.
/// @param displayName      the user’s display name if they have set one, otherwise not present.
/// @param mTz              the user’s time zone.
/// @param additionalFields additional profile fields.
public record UserProfile(
    URI avatarUrl, String displayName, String mTz, Map<String, Object> additionalFields) {
  public UserProfile {
    if (additionalFields != null) additionalFields = Map.copyOf(additionalFields);
  }

  /// Deserialization helper to accommodate additional unknown fields.
  ///
  /// @param raw input key-values from a response.
  /// @return deserialized [UserProfile] with corresponding values.
  @JsonCreator
  public static UserProfile of(Map<String, Object> raw) {
    Map<String, Object> copy = new HashMap<>(raw);

    String avatarUrlStr = (String) copy.remove("avatar_url");
    URI avatarUrl = avatarUrlStr != null ? URI.create(avatarUrlStr) : null;

    String displayName = (String) copy.remove("displayname");
    String mTz = (String) copy.remove("m.tz");

    return new UserProfile(avatarUrl, displayName, mTz, copy);
  }
}
