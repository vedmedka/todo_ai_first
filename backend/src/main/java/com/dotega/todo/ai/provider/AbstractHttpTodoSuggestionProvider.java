package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.application.AiSuggestionException;
import com.dotega.todo.ai.application.TodoSuggestionProvider;
import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;
import org.springframework.web.client.RestClient;

abstract class AbstractHttpTodoSuggestionProvider implements TodoSuggestionProvider {
  protected final AiProviderProperties.ProviderConfig config;
  protected final RestClient restClient;

  AbstractHttpTodoSuggestionProvider(AiProviderProperties.ProviderConfig config, RestClient.Builder restClientBuilder, String baseUrl) {
    this.config = config;
    this.restClient = restClientBuilder.baseUrl(baseUrl).build();
  }

  @Override
  public List<AiTodoSuggestion> suggestTodos(String text) {
    requireApiKey();
    try {
      return requestSuggestions(text);
    } catch (RuntimeException exception) {
      throw new AiSuggestionException("KI-Vorschläge konnten nicht erstellt werden. Bitte versuche es erneut.", exception);
    }
  }

  protected abstract List<AiTodoSuggestion> requestSuggestions(String text);

  protected void requireApiKey() {
    if (config == null || config.apiKey() == null || config.apiKey().isBlank()) {
      throw new AiSuggestionException("API key for selected AI provider is missing");
    }
  }
}
