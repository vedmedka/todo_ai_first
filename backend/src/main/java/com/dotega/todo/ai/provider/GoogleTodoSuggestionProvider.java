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
    Map<?, ?> response = restClient.post()
        .uri("/models/{model}:generateContent?key={key}", config.model(), config.apiKey())
        .body(Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt(text)))))))
        .retrieve()
        .body(Map.class);
    return parseSuggestionsJson(extractGoogleText(response));
  }

  private String prompt(String text) {
    return "Erstelle kurze deutsche Todo-Vorschläge aus dem folgenden Freitext. "
        + "Antworte ausschließlich als JSON im Format {\"suggestions\":[{\"title\":\"...\",\"dueDate\":null,\"reason\":\"...\"}]}. "
        + "Freitext: " + text;
  }

  private String extractGoogleText(Map<?, ?> response) {
    Object candidates = response == null ? null : response.get("candidates");
    if (candidates instanceof List<?> candidateItems) {
      for (Object candidate : candidateItems) {
        if (candidate instanceof Map<?, ?> candidateMap
            && candidateMap.get("content") instanceof Map<?, ?> content
            && content.get("parts") instanceof List<?> parts) {
          for (Object part : parts) {
            if (part instanceof Map<?, ?> partMap && partMap.get("text") instanceof String text) {
              return text;
            }
          }
        }
      }
    }
    throw new com.dotega.todo.ai.application.AiSuggestionException("Google response did not contain text output");
  }
}
