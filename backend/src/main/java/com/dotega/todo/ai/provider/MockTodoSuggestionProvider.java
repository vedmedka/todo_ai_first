package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.application.TodoSuggestionProvider;
import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MockTodoSuggestionProvider implements TodoSuggestionProvider {
  @Override
  public List<AiTodoSuggestion> suggestTodos(String text) {
    List<AiTodoSuggestion> suggestions = new ArrayList<>();
    String normalized = text.trim();
    if (normalized.toLowerCase().contains("präsentation")) {
      suggestions.add(new AiTodoSuggestion("Präsentation vorbereiten", nextFriday(), "Aus dem Freitext erkannt"));
    }
    if (normalized.toLowerCase().contains("einkauf") || normalized.toLowerCase().contains("einkaufen")) {
      suggestions.add(new AiTodoSuggestion("Einkaufen erledigen", null, "Aus dem Freitext erkannt"));
    }
    if (suggestions.isEmpty()) {
      suggestions.add(new AiTodoSuggestion("Aufgaben aus Beschreibung planen", null, "Mock-Vorschlag für lokale Entwicklung"));
    }
    return suggestions;
  }

  private LocalDate nextFriday() {
    LocalDate date = LocalDate.now();
    while (date.getDayOfWeek().getValue() != 5) {
      date = date.plusDays(1);
    }
    return date;
  }
}
