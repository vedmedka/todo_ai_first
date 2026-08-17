package com.dotega.todo.todos;

import static org.assertj.core.api.Assertions.assertThat;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.persistence.JdbcTodoRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JdbcTodoRepositoryTest {
  @Autowired
  private JdbcTodoRepository repository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @BeforeEach
  void cleanTodos() {
    jdbcTemplate.update("delete from todos");
    jdbcTemplate.update("delete from todo_lists");
    jdbcTemplate.update(
        "insert into todo_lists (id, title) values ('00000000-0000-0000-0000-000000000001', 'Inbox')");
  }

  @Test
  void createsAndListsTodosInDefaultList() {
    var created = repository.create(TodoList.DEFAULT_INBOX_ID, "  Einkaufen  ", LocalDate.parse("2026-08-21"));

    assertThat(created.title()).isEqualTo("Einkaufen");
    assertThat(created.dueDate()).isEqualTo(LocalDate.parse("2026-08-21"));
    assertThat(repository.findByListId(TodoList.DEFAULT_INBOX_ID)).extracting("id").containsExactly(created.id());
  }

  @Test
  void patchesAndDeletesTodo() {
    var created = repository.create(TodoList.DEFAULT_INBOX_ID, "Einkaufen", null);

    var patched = repository.patch(TodoList.DEFAULT_INBOX_ID, created.id(), new TodoPatch("Erledigt einkaufen", true, null));

    assertThat(patched).isPresent();
    assertThat(patched.get().title()).isEqualTo("Erledigt einkaufen");
    assertThat(patched.get().completed()).isTrue();
    assertThat(repository.delete(TodoList.DEFAULT_INBOX_ID, created.id())).isTrue();
    assertThat(repository.delete(TodoList.DEFAULT_INBOX_ID, created.id())).isFalse();
  }
}
