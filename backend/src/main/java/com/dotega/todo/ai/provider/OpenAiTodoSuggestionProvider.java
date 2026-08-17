package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.domain.AiTodoSuggestion;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestClient;

public class OpenAiTodoSuggestionProvider extends AbstractHttpTodoSuggestionProvider {
  public OpenAiTodoSuggestionProvider(AiProviderProperties.ProviderConfig config, RestClient.Builder restClientBuilder) {
    super(config, restClientBuilder, "https://api.openai.com/v1");
  }

  @Override
  protected List<AiTodoSuggestion> requestSuggestions(String text) {
    Map<?, ?> response = restClient.post()
        .uri("/responses")
        .header("Authorization", "Bearer " + config.apiKey())
        .body(new LinkedHashMap<>(Map.of(
            "model", config.model(),
            "input", prompt(text))))
        .retrieve()
        .body(Map.class);
    return parseSuggestionsJson(extractOpenAiText(response));
  }

  private String prompt(String text) {
    return "Erstelle kurze deutsche Todo-Vorschläge aus dem folgenden Freitext. "
        + "Antworte ausschließlich als JSON im Format {\"suggestions\":[{\"title\":\"...\",\"dueDate\":null,\"reason\":\"...\"}]}. "
        + "Freitext: " + text;
  }

  private String extractOpenAiText(Map<?, ?> response) {
    Object output = response == null ? null : response.get("output");
    if (output instanceof List<?> outputItems) {
      for (Object outputItem : outputItems) {
        if (outputItem instanceof Map<?, ?> outputMap && outputMap.get("content") instanceof List<?> contents) {
          for (Object content : contents) {
            if (content instanceof Map<?, ?> contentMap && contentMap.get("text") instanceof String text) {
              return text;
            }
          }
        }
      }
    }
    Object outputText = response == null ? null : response.get("output_text");
    if (outputText instanceof String text) {
      return text;
    }
    throw new com.dotega.todo.ai.application.AiSuggestionException("OpenAI response did not contain text output");
  }
}
