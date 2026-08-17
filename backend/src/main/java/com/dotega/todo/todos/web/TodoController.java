package com.dotega.todo.todos.web;

import com.dotega.todo.todos.application.TodoPatch;
import com.dotega.todo.todos.application.TodoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/todo-lists/default/todos")
public class TodoController {
  private final TodoService service;

  public TodoController(TodoService service) {
    this.service = service;
  }

  @GetMapping
  public List<TodoResponse> list() {
    return service.listDefaultTodos().stream().map(TodoResponse::from).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TodoResponse create(@Valid @RequestBody CreateTodoRequest request) {
    return TodoResponse.from(service.createDefaultTodo(request.title(), request.dueDate()));
  }

  @PatchMapping("/{todoId}")
  public TodoResponse update(@PathVariable UUID todoId, @Valid @RequestBody UpdateTodoRequest request) {
    return TodoResponse.from(service.updateDefaultTodo(todoId, new TodoPatch(request.title(), request.completed(), request.dueDate())));
  }

  @DeleteMapping("/{todoId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID todoId) {
    service.deleteDefaultTodo(todoId);
  }
}
