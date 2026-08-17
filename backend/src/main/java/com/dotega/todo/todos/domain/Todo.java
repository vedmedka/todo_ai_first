package com.dotega.todo.todos.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Todo(
    UUID id,
    UUID todoListId,
    String title,
    boolean completed,
    LocalDate dueDate,
    Instant createdAt,
    Instant updatedAt
) {
  public Todo {
    title = normalizeTitle(title);
  }

  public static String normalizeTitle(String rawTitle) {
    if (rawTitle == null || rawTitle.trim().isEmpty()) {
      throw new InvalidTodoException("Todo title must not be blank");
    }
    return rawTitle.trim();
  }
}
