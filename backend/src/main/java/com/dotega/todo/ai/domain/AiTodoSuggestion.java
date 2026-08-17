package com.dotega.todo.ai.domain;

import java.time.LocalDate;

public record AiTodoSuggestion(String title, LocalDate dueDate, String reason) {
  public AiTodoSuggestion {
    title = normalize(title);
  }

  private static String normalize(String rawTitle) {
    if (rawTitle == null || rawTitle.trim().isEmpty()) {
      throw new IllegalArgumentException("AI suggestion title must not be blank");
    }
    return rawTitle.trim();
  }
}
