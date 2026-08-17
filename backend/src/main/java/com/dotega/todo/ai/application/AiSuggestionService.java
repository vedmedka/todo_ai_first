package com.dotega.todo.ai.application;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AiSuggestionService {
  private final TodoSuggestionProvider provider;

  public AiSuggestionService(TodoSuggestionProvider provider) {
    this.provider = provider;
  }

  public List<AiTodoSuggestion> suggest(String text) {
    if (text == null || text.trim().isEmpty()) {
      throw new AiSuggestionException("Bitte beschreibe deine Aufgaben");
    }
    List<AiTodoSuggestion> suggestions = provider.suggestTodos(text.trim());
    if (suggestions.isEmpty()) {
      throw new AiSuggestionException("KI hat keine Todo-Vorschläge erstellt");
    }
    return suggestions;
  }
}
