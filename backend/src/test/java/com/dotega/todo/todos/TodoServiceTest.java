package com.dotega.todo.todos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.application.TodoNotFoundException;
import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.application.TodoRepository;
import com.dotega.todo.todos.application.TodoService;
import com.dotega.todo.todos.domain.Todo;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TodoServiceTest {
  @Test
  void createsTodoInDefaultInbox() {
    FakeTodoRepository repository = new FakeTodoRepository();
    TodoService service = new TodoService(repository);

    Todo created = service.createDefaultTodo("Einkaufen", LocalDate.parse("2026-08-21"));

    assertThat(created.todoListId()).isEqualTo(TodoList.DEFAULT_INBOX_ID);
    assertThat(repository.todos).contains(created);
  }

  @Test
  void throwsWhenUpdatingMissingTodo() {
    TodoService service = new TodoService(new FakeTodoRepository());

    assertThatThrownBy(() -> service.updateDefaultTodo(UUID.randomUUID(), new TodoPatch(null, true, null)))
        .isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  void deletesExistingTodo() {
    FakeTodoRepository repository = new FakeTodoRepository();
    TodoService service = new TodoService(repository);
    Todo created = service.createDefaultTodo("Einkaufen", null);

    service.deleteDefaultTodo(created.id());

    assertThat(repository.todos).isEmpty();
  }

  @Test
  void throwsWhenDeletingMissingTodo() {
    TodoService service = new TodoService(new FakeTodoRepository());

    assertThatThrownBy(() -> service.deleteDefaultTodo(UUID.randomUUID()))
        .isInstanceOf(TodoNotFoundException.class);
  }

  private static final class FakeTodoRepository implements TodoRepository {
    private final List<Todo> todos = new ArrayList<>();

    @Override
    public List<Todo> findByListId(UUID todoListId) {
      return todos.stream().filter(todo -> todo.todoListId().equals(todoListId)).toList();
    }

    @Override
    public Todo create(UUID todoListId, String title, LocalDate dueDate) {
      Instant now = Instant.parse("2026-08-17T10:00:00Z");
      Todo todo = new Todo(UUID.randomUUID(), todoListId, title, false, dueDate, now, now);
      todos.add(todo);
      return todo;
    }

    @Override
    public Optional<Todo> patch(UUID todoListId, UUID todoId, TodoPatch patch) {
      return Optional.empty();
    }

    @Override
    public boolean delete(UUID todoListId, UUID todoId) {
      return todos.removeIf(todo -> todo.todoListId().equals(todoListId) && todo.id().equals(todoId));
    }
  }
}
