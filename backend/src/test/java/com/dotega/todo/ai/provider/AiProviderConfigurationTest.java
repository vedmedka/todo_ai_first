package com.dotega.todo.ai.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dotega.todo.ai.application.AiSuggestionException;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class AiProviderConfigurationTest {
  private final AiProviderConfiguration configuration = new AiProviderConfiguration();
  private final RestClient.Builder restClientBuilder = RestClient.builder();

  @Test
  void selectsMockProviderByDefault() {
    var provider = configuration.todoSuggestionProvider(
        new AiProviderProperties(null, null, null, null),
        restClientBuilder);

    assertThat(provider).isInstanceOf(MockTodoSuggestionProvider.class);
  }

  @Test
  void selectsOpenAiProvider() {
    var provider = configuration.todoSuggestionProvider(
        properties("openai"),
        restClientBuilder);

    assertThat(provider).isInstanceOf(OpenAiTodoSuggestionProvider.class);
  }

  @Test
  void selectsAnthropicProvider() {
    var provider = configuration.todoSuggestionProvider(
        properties("anthropic"),
        restClientBuilder);

    assertThat(provider).isInstanceOf(AnthropicTodoSuggestionProvider.class);
  }

  @Test
  void selectsGoogleProvider() {
    var provider = configuration.todoSuggestionProvider(
        properties("google"),
        restClientBuilder);

    assertThat(provider).isInstanceOf(GoogleTodoSuggestionProvider.class);
  }

  @Test
  void rejectsUnknownProvider() {
    assertThatThrownBy(() -> configuration.todoSuggestionProvider(properties("unknown"), restClientBuilder))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Unsupported AI provider");
  }

  @Test
  void realProviderReportsMissingApiKeyClearly() {
    var provider = new OpenAiTodoSuggestionProvider(new AiProviderProperties.ProviderConfig("", "model"), restClientBuilder);

    assertThatThrownBy(() -> provider.suggestTodos("Plane meine Woche"))
        .isInstanceOf(AiSuggestionException.class)
        .hasMessageContaining("API key");
  }

  private AiProviderProperties properties(String provider) {
    var config = new AiProviderProperties.ProviderConfig("key", "model");
    return new AiProviderProperties(provider, config, config, config);
  }
}
