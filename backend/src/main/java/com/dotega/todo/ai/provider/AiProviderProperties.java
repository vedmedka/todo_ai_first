package com.dotega.todo.ai.provider;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "todo.ai")
public record AiProviderProperties(
    String provider,
    ProviderConfig openai,
    ProviderConfig anthropic,
    ProviderConfig google
) {
  public record ProviderConfig(String apiKey, String model) {
  }
}
