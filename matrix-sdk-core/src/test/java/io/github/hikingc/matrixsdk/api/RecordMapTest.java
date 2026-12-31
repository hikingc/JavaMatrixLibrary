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
package io.github.hikingc.matrixsdk.api;

import static org.junit.jupiter.api.Assertions.*;

import io.github.hikingc.matrixsdk.api.events.RoomMembers;
import io.github.hikingc.matrixsdk.api.events.matrix.ephemeral.EphemeralReceipt;
import io.github.hikingc.matrixsdk.api.events.sync.Sync;
import io.github.hikingc.matrixsdk.api.identifiers.UserID;
import io.github.hikingc.matrixsdk.api.rooms.ThirdPartySigned;
import io.github.hikingc.matrixsdk.api.userdata.UserProfile;
import io.github.hikingc.matrixsdk.services.utils.Mapper;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RecordMapTest {
  @Test
  void roomMembersSnapshotTheInputAndCannotBeMutatedThroughTheAccessor() {
    var members = new HashMap<String, RoomMembers.RoomMember>();
    var member = new RoomMembers.RoomMember(null, "Alice");
    members.put("@alice:example.org", member);
    var room = new RoomMembers(members);

    members.clear();
    assertEquals(Map.of("@alice:example.org", member), room.joined());
    assertThrows(UnsupportedOperationException.class, () -> room.joined().clear());
  }

  @Test
  void roomMembersRejectNullKeysAndValues() {
    var members = new HashMap<String, RoomMembers.RoomMember>();
    members.put(null, new RoomMembers.RoomMember(null, "Alice"));
    assertThrows(NullPointerException.class, () -> new RoomMembers(members));

    members.clear();
    members.put("@alice:example.org", null);
    assertThrows(NullPointerException.class, () -> new RoomMembers(members));
  }

  @Test
  void deserializedRoomMembersAreReadOnly() {
    var json = """
        {"joined":{"@alice:example.org":{"display_name":"Alice"}}}
        """;
    var room = Mapper.getObjectFromInputStream(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), RoomMembers.class);

    assertTrue(room.joined().containsKey("@alice:example.org"));
    assertThrows(UnsupportedOperationException.class, () -> room.joined().clear());
  }

  @Test
  void omittedSyncAndReceiptMapsStayAbsent() {
    var rooms = new Sync.Rooms(null, new HashMap<>(), null, null);
    assertNull(rooms.invite());
    assertNull(rooms.knock());
    assertNull(rooms.leave());
    assertThrows(UnsupportedOperationException.class, () -> rooms.join().clear());

    var receipts = new EphemeralReceipt.EventReceipts(new HashMap<>(), null);
    assertNull(receipts.mReadPrivate());
    assertThrows(UnsupportedOperationException.class, () -> receipts.mRead().clear());
  }

  @Test
  void snapshotsBothLevelsOfNestedMaps() {
    var fields = new HashMap<>(Map.of("key", "value"));
    var signed = new ThirdPartySigned(
        UserID.create("@alice:example.org"), UserID.create("@bob:example.org"),
        Map.of("example.org", fields), "example");

    fields.clear();
    assertEquals("value", signed.signatures().get("example.org").get("key"));
    assertThrows(UnsupportedOperationException.class,
        () -> signed.signatures().get("example.org").clear());
  }

  @Test
  void profileExtrasAreReadOnlyForBothConstructionPaths() {
    var input = new HashMap<String, Object>();
    input.put("custom", "value");
    var direct = new UserProfile(null, null, null, input);
    var decoded = UserProfile.of(input);

    input.clear();
    assertEquals(decoded, direct);
    assertThrows(UnsupportedOperationException.class, () -> direct.additionalFields().clear());
  }
}
