package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestClient;

public class OpenAiTodoSuggestionProvider extends AbstractHttpTodoSuggestionProvider {
  public OpenAiTodoSuggestionProvider(AiProviderProperties.ProviderConfig config, RestClient.Builder restClientBuilder) {
    super(config, restClientBuilder, "https://api.openai.com/v1");
  }

  @Override
  protected List<AiTodoSuggestion> requestSuggestions(String text) {
    restClient.post()
        .uri("/responses")
        .header("Authorization", "Bearer " + config.apiKey())
        .body(Map.of(
            "model", config.model(),
            "input", "Create concise German todo suggestions from this text and return structured JSON only: " + text))
        .retrieve()
        .toBodilessEntity();
    return List.of(new AiTodoSuggestion("KI-Vorschläge prüfen", null, "OpenAI provider call completed"));
  }
}
