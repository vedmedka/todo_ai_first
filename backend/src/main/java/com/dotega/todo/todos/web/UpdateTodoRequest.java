package com.dotega.todo.todos.web;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateTodoRequest(
    @Size(max = 240, message = "Der Titel darf höchstens 240 Zeichen lang sein")
    String title,
    Boolean completed,
    LocalDate dueDate
) {
}
