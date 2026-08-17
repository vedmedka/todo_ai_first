package com.dotega.todo.todos;

import static org.assertj.core.api.Assertions.assertThat;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.persistence.JdbcTodoRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.TestPropertySource;

@JdbcTest
@Import(JdbcTodoRepository.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:repo_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@Sql(statements = {
    "create table if not exists todo_lists (id uuid primary key, title varchar(160) not null, created_at timestamp with time zone not null default now())",
    "create table if not exists todos (id uuid primary key, todo_list_id uuid not null references todo_lists(id) on delete cascade, title varchar(240) not null, completed boolean not null default false, due_date date, created_at timestamp with time zone not null default now(), updated_at timestamp with time zone not null default now())",
    "delete from todos",
    "delete from todo_lists",
    "insert into todo_lists (id, title) values ('00000000-0000-0000-0000-000000000001', 'Inbox')"
})
class JdbcTodoRepositoryTest {
  @Autowired
  private JdbcTodoRepository repository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @BeforeEach
  void cleanTodos() {
    jdbcTemplate.update("delete from todos");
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
