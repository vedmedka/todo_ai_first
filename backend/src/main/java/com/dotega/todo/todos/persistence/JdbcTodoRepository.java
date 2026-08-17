package com.dotega.todo.todos.persistence;

import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.application.TodoRepository;
import com.dotega.todo.todos.domain.Todo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTodoRepository implements TodoRepository {
  private final JdbcClient jdbcClient;

  public JdbcTodoRepository(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  @Override
  public List<Todo> findByListId(UUID todoListId) {
    return jdbcClient.sql("""
            select id, todo_list_id, title, completed, due_date, created_at, updated_at
            from todos
            where todo_list_id = :todoListId
            order by completed asc, created_at desc
            """)
        .param("todoListId", todoListId)
        .query(this::mapTodo)
        .list();
  }

  @Override
  public Todo create(UUID todoListId, String title, LocalDate dueDate) {
    String normalizedTitle = Todo.normalizeTitle(title);
    UUID id = UUID.randomUUID();
    jdbcClient.sql("""
            insert into todos (id, todo_list_id, title, due_date)
            values (:id, :todoListId, :title, :dueDate)
            """)
        .param("id", id)
        .param("todoListId", todoListId)
        .param("title", normalizedTitle)
        .param("dueDate", dueDate)
        .update();
    return findById(todoListId, id).orElseThrow();
  }

  @Override
  public Optional<Todo> patch(UUID todoListId, UUID todoId, TodoPatch patch) {
    String normalizedTitle = patch.title() == null ? null : Todo.normalizeTitle(patch.title());
    int updated = jdbcClient.sql("""
            update todos
            set title = coalesce(:title, title),
                completed = coalesce(:completed, completed),
                due_date = coalesce(:dueDate, due_date),
                updated_at = now()
            where todo_list_id = :todoListId and id = :todoId
            """)
        .param("title", normalizedTitle)
        .param("completed", patch.completed())
        .param("dueDate", patch.dueDate())
        .param("todoListId", todoListId)
        .param("todoId", todoId)
        .update();
    if (updated == 0) {
      return Optional.empty();
    }
    return findById(todoListId, todoId);
  }

  private Optional<Todo> findById(UUID todoListId, UUID todoId) {
    return jdbcClient.sql("""
            select id, todo_list_id, title, completed, due_date, created_at, updated_at
            from todos
            where todo_list_id = :todoListId and id = :todoId
            """)
        .param("todoListId", todoListId)
        .param("todoId", todoId)
        .query(this::mapTodo)
        .optional();
  }

  @Override
  public boolean delete(UUID todoListId, UUID todoId) {
    return jdbcClient.sql("delete from todos where todo_list_id = :todoListId and id = :todoId")
        .param("todoListId", todoListId)
        .param("todoId", todoId)
        .update() > 0;
  }

  private Todo mapTodo(ResultSet rs, int rowNum) throws SQLException {
    return new Todo(
        rs.getObject("id", UUID.class),
        rs.getObject("todo_list_id", UUID.class),
        rs.getString("title"),
        rs.getBoolean("completed"),
        rs.getObject("due_date", LocalDate.class),
        rs.getTimestamp("created_at").toInstant(),
        rs.getTimestamp("updated_at").toInstant());
  }
}
