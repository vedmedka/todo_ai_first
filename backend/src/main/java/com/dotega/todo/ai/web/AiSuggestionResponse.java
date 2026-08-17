package com.dotega.todo.ai.web;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.time.LocalDate;
import java.util.List;

public record AiSuggestionResponse(List<Suggestion> suggestions) {
  public AiSuggestionResponse {
    suggestions = List.copyOf(suggestions);
  }

  public static AiSuggestionResponse from(List<AiTodoSuggestion> suggestions) {
    return new AiSuggestionResponse(suggestions.stream().map(Suggestion::from).toList());
  }

  public record Suggestion(String title, LocalDate dueDate, String reason) {
    static Suggestion from(AiTodoSuggestion suggestion) {
      return new Suggestion(suggestion.title(), suggestion.dueDate(), suggestion.reason());
    }
  }
}
