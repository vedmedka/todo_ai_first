package com.dotega.todo.todos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.domain.InvalidTodoException;
import com.dotega.todo.todos.domain.Todo;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TodoDomainTest {
  @Test
  void trimsTodoTitle() {
    Todo todo = new Todo(UUID.randomUUID(), TodoList.DEFAULT_INBOX_ID, "  Einkauf  ", false, null, Instant.now(), Instant.now());

    assertThat(todo.title()).isEqualTo("Einkauf");
  }

  @Test
  void rejectsBlankTodoTitle() {
    assertThatThrownBy(() -> Todo.normalizeTitle("   "))
        .isInstanceOf(InvalidTodoException.class)
        .hasMessageContaining("must not be blank");
  }

  @Test
  void rejectsNullTodoTitle() {
    assertThatThrownBy(() -> Todo.normalizeTitle(null))
        .isInstanceOf(InvalidTodoException.class);
  }
}
