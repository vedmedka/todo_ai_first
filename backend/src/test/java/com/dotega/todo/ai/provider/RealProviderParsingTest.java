package com.dotega.todo.ai.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RealProviderParsingTest {
  @Test
  void openAiProviderParsesResponseTextIntoSuggestions() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("https://api.openai.com/v1/responses"))
        .andExpect(header("Authorization", "Bearer key"))
        .andRespond(withSuccess("""
            {
              "output": [
                {
                  "content": [
                    {
                      "text": "{\\"suggestions\\":[{\\"title\\":\\"Präsentation vorbereiten\\",\\"dueDate\\":\\"2026-08-21\\",\\"reason\\":\\"Frist erkannt\\"}]}"
                    }
                  ]
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));
    var provider = new OpenAiTodoSuggestionProvider(config(), builder);

    var suggestions = provider.suggestTodos("Präsentation bis Freitag");

    assertThat(suggestions).hasSize(1);
    assertThat(suggestions.get(0).title()).isEqualTo("Präsentation vorbereiten");
    assertThat(suggestions.get(0).dueDate()).hasToString("2026-08-21");
    server.verify();
  }

  @Test
  void anthropicProviderParsesResponseTextIntoSuggestions() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("https://api.anthropic.com/v1/messages"))
        .andExpect(header("x-api-key", "key"))
        .andRespond(withSuccess("""
            {
              "content": [
                {
                  "text": "{\\"suggestions\\":[{\\"title\\":\\"Einkaufen erledigen\\",\\"dueDate\\":null,\\"reason\\":\\"Aufgabe erkannt\\"}]}"
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));
    var provider = new AnthropicTodoSuggestionProvider(config(), builder);

    var suggestions = provider.suggestTodos("einkaufen");

    assertThat(suggestions).extracting("title").containsExactly("Einkaufen erledigen");
    server.verify();
  }

  @Test
  void googleProviderParsesResponseTextIntoSuggestions() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/model:generateContent?key=key"))
        .andRespond(withSuccess("""
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      {
                        "text": "{\\"suggestions\\":[{\\"title\\":\\"Bewerbung abschicken\\",\\"dueDate\\":null,\\"reason\\":\\"Aufgabe erkannt\\"}]}"
                      }
                    ]
                  }
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));
    var provider = new GoogleTodoSuggestionProvider(config(), builder);

    var suggestions = provider.suggestTodos("bewerbung");

    assertThat(suggestions).extracting("title").containsExactly("Bewerbung abschicken");
    server.verify();
  }

  private AiProviderProperties.ProviderConfig config() {
    return new AiProviderProperties.ProviderConfig("key", "model");
  }
}
