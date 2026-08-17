package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.application.AiSuggestionException;
import com.dotega.todo.ai.application.TodoSuggestionProvider;
import com.dotega.todo.ai.domain.AiTodoSuggestion;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.client.RestClient;

abstract class AbstractHttpTodoSuggestionProvider implements TodoSuggestionProvider {
  protected final AiProviderProperties.ProviderConfig config;
  protected final RestClient restClient;
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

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

  protected List<AiTodoSuggestion> parseSuggestionsJson(String rawText) {
    try {
      JsonNode root = OBJECT_MAPPER.readTree(extractJson(rawText));
      JsonNode suggestionsNode = root.path("suggestions");
      if (!suggestionsNode.isArray()) {
        throw new AiSuggestionException("AI response did not contain suggestions");
      }
      List<AiTodoSuggestion> suggestions = new ArrayList<>();
      for (JsonNode suggestionNode : suggestionsNode) {
        String title = textOrNull(suggestionNode.path("title"));
        LocalDate dueDate = dateOrNull(suggestionNode.path("dueDate"));
        String reason = textOrNull(suggestionNode.path("reason"));
        suggestions.add(new AiTodoSuggestion(title, dueDate, reason));
      }
      return suggestions;
    } catch (AiSuggestionException exception) {
      throw exception;
    } catch (RuntimeException | java.io.IOException exception) {
      throw new AiSuggestionException("AI response could not be parsed", exception);
    }
  }

  private String extractJson(String rawText) {
    if (rawText == null || rawText.isBlank()) {
      throw new AiSuggestionException("AI response was empty");
    }
    int start = rawText.indexOf('{');
    int end = rawText.lastIndexOf('}');
    if (start < 0 || end < start) {
      throw new AiSuggestionException("AI response did not contain JSON");
    }
    return rawText.substring(start, end + 1);
  }

  private String textOrNull(JsonNode node) {
    if (node == null || node.isMissingNode() || node.isNull()) {
      return null;
    }
    String value = node.asText();
    return value == null || value.isBlank() ? null : value;
  }

  private LocalDate dateOrNull(JsonNode node) {
    String value = textOrNull(node);
    return value == null ? null : LocalDate.parse(value);
  }
}
