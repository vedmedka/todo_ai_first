package com.dotega.todo.todolists.domain;

import java.time.Instant;
import java.util.UUID;

public record TodoList(UUID id, String title, Instant createdAt) {
  public static final UUID DEFAULT_INBOX_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
}
