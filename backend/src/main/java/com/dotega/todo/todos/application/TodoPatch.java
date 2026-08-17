package com.dotega.todo.todos.application;

import java.time.LocalDate;

public record TodoPatch(String title, Boolean completed, LocalDate dueDate) {
}
