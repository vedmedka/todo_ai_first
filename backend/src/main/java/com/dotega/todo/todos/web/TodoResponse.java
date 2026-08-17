package com.dotega.todo.todos.web;

import com.dotega.todo.todos.domain.Todo;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TodoResponse(
    UUID id,
    String title,
    boolean completed,
    LocalDate dueDate,
    Instant createdAt,
    Instant updatedAt
) {
  public static TodoResponse from(Todo todo) {
    return new TodoResponse(todo.id(), todo.title(), todo.completed(), todo.dueDate(), todo.createdAt(), todo.updatedAt());
  }
}
