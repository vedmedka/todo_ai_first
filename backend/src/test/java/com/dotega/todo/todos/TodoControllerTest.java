package com.dotega.todo.todos;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dotega.todo.todolists.domain.TodoList;
import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.application.TodoService;
import com.dotega.todo.todos.domain.Todo;
import com.dotega.todo.todos.web.TodoController;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
class TodoControllerTest {
  @Autowired
  private MockMvc mvc;

  @MockBean
  private TodoService service;

  @Test
  void listsTodos() throws Exception {
    when(service.listDefaultTodos()).thenReturn(List.of(todo(UUID.randomUUID(), "Einkaufen", false)));

    mvc.perform(get("/api/todo-lists/default/todos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Einkaufen"));
  }

  @Test
  void createsTodo() throws Exception {
    when(service.createDefaultTodo(eq("  Präsentation vorbereiten  "), eq(LocalDate.parse("2026-08-21"))))
        .thenReturn(todo(UUID.randomUUID(), "Präsentation vorbereiten", false));

    mvc.perform(post("/api/todo-lists/default/todos")
            .contentType("application/json")
            .content("{\"title\":\"  Präsentation vorbereiten  \",\"dueDate\":\"2026-08-21\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id", notNullValue()))
        .andExpect(jsonPath("$.title").value("Präsentation vorbereiten"));
  }

  @Test
  void updatesTodo() throws Exception {
    UUID id = UUID.randomUUID();
    when(service.updateDefaultTodo(eq(id), any(TodoPatch.class))).thenReturn(todo(id, "Präsentation vorbereiten", true));

    mvc.perform(patch("/api/todo-lists/default/todos/" + id)
            .contentType("application/json")
            .content("{\"completed\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completed").value(true));
  }

  @Test
  void deletesTodo() throws Exception {
    UUID id = UUID.randomUUID();
    mvc.perform(delete("/api/todo-lists/default/todos/" + id))
        .andExpect(status().isNoContent());

    verify(service).deleteDefaultTodo(id);
  }

  @Test
  void rejectsBlankTodoTitle() throws Exception {
    mvc.perform(post("/api/todo-lists/default/todos")
            .contentType("application/json")
            .content("{\"title\":\"   \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }

  private Todo todo(UUID id, String title, boolean completed) {
    Instant now = Instant.parse("2026-08-17T10:00:00Z");
    return new Todo(id, TodoList.DEFAULT_INBOX_ID, title, completed, null, now, now);
  }
}
