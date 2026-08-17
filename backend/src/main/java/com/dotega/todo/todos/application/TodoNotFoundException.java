package com.dotega.todo.todos.application;

import java.util.UUID;

public class TodoNotFoundException extends RuntimeException {
  public TodoNotFoundException(UUID id) {
    super("Todo not found: " + id);
  }
}
