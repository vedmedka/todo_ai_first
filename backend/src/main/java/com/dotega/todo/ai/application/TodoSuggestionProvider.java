package com.dotega.todo.ai.application;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;

public interface TodoSuggestionProvider {
  List<AiTodoSuggestion> suggestTodos(String text);
}
