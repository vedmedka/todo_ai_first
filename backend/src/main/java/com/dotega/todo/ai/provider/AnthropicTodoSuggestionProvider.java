package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestClient;

public class AnthropicTodoSuggestionProvider extends AbstractHttpTodoSuggestionProvider {
  public AnthropicTodoSuggestionProvider(AiProviderProperties.ProviderConfig config, RestClient.Builder restClientBuilder) {
    super(config, restClientBuilder, "https://api.anthropic.com/v1");
  }

  @Override
  protected List<AiTodoSuggestion> requestSuggestions(String text) {
    Map<?, ?> response = restClient.post()
        .uri("/messages")
        .header("x-api-key", config.apiKey())
        .header("anthropic-version", "2023-06-01")
        .body(Map.of(
            "model", config.model(),
            "max_tokens", 500,
            "messages", List.of(Map.of("role", "user", "content", prompt(text)))))
        .retrieve()
        .body(Map.class);
    return parseSuggestionsJson(extractAnthropicText(response));
  }

  private String prompt(String text) {
    return "Erstelle kurze deutsche Todo-Vorschläge aus dem folgenden Freitext. "
        + "Antworte ausschließlich als JSON im Format {\"suggestions\":[{\"title\":\"...\",\"dueDate\":null,\"reason\":\"...\"}]}. "
        + "Freitext: " + text;
  }

  private String extractAnthropicText(Map<?, ?> response) {
    Object content = response == null ? null : response.get("content");
    if (content instanceof List<?> items) {
      for (Object item : items) {
        if (item instanceof Map<?, ?> contentMap && contentMap.get("text") instanceof String text) {
          return text;
        }
      }
    }
    throw new com.dotega.todo.ai.application.AiSuggestionException("Anthropic response did not contain text output");
  }
}
