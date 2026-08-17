package com.dotega.todo.todos.application;

import com.dotega.todo.todos.domain.Todo;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoRepository {
  List<Todo> findByListId(UUID todoListId);

  Todo create(UUID todoListId, String title, LocalDate dueDate);

  Optional<Todo> patch(UUID todoListId, UUID todoId, TodoPatch patch);

  boolean delete(UUID todoListId, UUID todoId);
}
