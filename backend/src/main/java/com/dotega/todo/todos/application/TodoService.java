package com.dotega.todo.todos.application;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.domain.Todo;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class TodoService {
  private final TodoRepository repository;

  public TodoService(TodoRepository repository) {
    this.repository = repository;
  }

  public List<Todo> listDefaultTodos() {
    return repository.findByListId(TodoList.DEFAULT_INBOX_ID);
  }

  public Todo createDefaultTodo(String title, LocalDate dueDate) {
    return repository.create(TodoList.DEFAULT_INBOX_ID, title, dueDate);
  }

  public Todo updateDefaultTodo(UUID todoId, TodoPatch patch) {
    return repository.patch(TodoList.DEFAULT_INBOX_ID, todoId, patch)
        .orElseThrow(() -> new TodoNotFoundException(todoId));
  }

  public void deleteDefaultTodo(UUID todoId) {
    if (!repository.delete(TodoList.DEFAULT_INBOX_ID, todoId)) {
      throw new TodoNotFoundException(todoId);
    }
  }
}
