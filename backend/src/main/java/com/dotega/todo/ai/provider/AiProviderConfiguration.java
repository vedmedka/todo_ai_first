package com.dotega.todo.ai.provider;

import com.dotega.todo.ai.application.TodoSuggestionProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(AiProviderProperties.class)
public class AiProviderConfiguration {
  @Bean
  TodoSuggestionProvider todoSuggestionProvider(AiProviderProperties properties, RestClient.Builder restClientBuilder) {
    String provider = properties.provider() == null ? "mock" : properties.provider().toLowerCase();
    return switch (provider) {
      case "openai" -> new OpenAiTodoSuggestionProvider(properties.openai(), restClientBuilder);
      case "anthropic" -> new AnthropicTodoSuggestionProvider(properties.anthropic(), restClientBuilder);
      case "google" -> new GoogleTodoSuggestionProvider(properties.google(), restClientBuilder);
      case "mock" -> new MockTodoSuggestionProvider();
      default -> throw new IllegalStateException("Unsupported AI provider: " + properties.provider());
    };
  }
}
