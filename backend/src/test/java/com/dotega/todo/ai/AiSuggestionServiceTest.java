package com.dotega.todo.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dotega.todo.ai.application.AiSuggestionException;
import com.dotega.todo.ai.application.AiSuggestionService;
import com.dotega.todo.ai.provider.MockTodoSuggestionProvider;
import org.junit.jupiter.api.Test;

class AiSuggestionServiceTest {
  @Test
  void mockProviderCreatesDeterministicSuggestions() {
    AiSuggestionService service = new AiSuggestionService(new MockTodoSuggestionProvider());

    var suggestions = service.suggest("Ich muss bis Freitag die Präsentation vorbereiten und einkaufen.");

    assertThat(suggestions).extracting("title")
        .contains("Präsentation vorbereiten", "Einkaufen erledigen");
  }

  @Test
  void rejectsBlankPrompt() {
    AiSuggestionService service = new AiSuggestionService(new MockTodoSuggestionProvider());

    assertThatThrownBy(() -> service.suggest(" "))
        .isInstanceOf(AiSuggestionException.class)
        .hasMessageContaining("Bitte beschreibe");
  }
}
