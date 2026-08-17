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
    restClient.post()
        .uri("/messages")
        .header("x-api-key", config.apiKey())
        .header("anthropic-version", "2023-06-01")
        .body(Map.of(
            "model", config.model(),
            "max_tokens", 500,
            "messages", List.of(Map.of("role", "user", "content", "Create German todo suggestions as JSON: " + text))))
        .retrieve()
        .toBodilessEntity();
    return List.of(new AiTodoSuggestion("KI-Vorschläge prüfen", null, "Anthropic provider call completed"));
  }
}
