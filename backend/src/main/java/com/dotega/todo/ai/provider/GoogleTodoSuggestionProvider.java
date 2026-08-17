package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestClient;

public class GoogleTodoSuggestionProvider extends AbstractHttpTodoSuggestionProvider {
  public GoogleTodoSuggestionProvider(AiProviderProperties.ProviderConfig config, RestClient.Builder restClientBuilder) {
    super(config, restClientBuilder, "https://generativelanguage.googleapis.com/v1beta");
  }

  @Override
  protected List<AiTodoSuggestion> requestSuggestions(String text) {
    restClient.post()
        .uri("/models/{model}:generateContent?key={key}", config.model(), config.apiKey())
        .body(Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", "Create German todo suggestions as JSON: " + text))))))
        .retrieve()
        .toBodilessEntity();
    return List.of(new AiTodoSuggestion("KI-Vorschläge prüfen", null, "Google provider call completed"));
  }
}
