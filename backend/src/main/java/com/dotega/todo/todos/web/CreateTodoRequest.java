package com.dotega.todo.todos.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateTodoRequest(
    @NotBlank(message = "Bitte gib einen Titel ein")
    @Size(max = 240, message = "Der Titel darf höchstens 240 Zeichen lang sein")
    String title,
    LocalDate dueDate
) {
}
