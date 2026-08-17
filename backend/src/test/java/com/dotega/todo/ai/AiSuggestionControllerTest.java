package com.dotega.todo.ai;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dotega.todo.ai.application.AiSuggestionService;
import com.dotega.todo.ai.domain.AiTodoSuggestion;
import com.dotega.todo.ai.web.AiSuggestionController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AiSuggestionController.class)
class AiSuggestionControllerTest {
  @Autowired
  private MockMvc mvc;

  @MockBean
  private AiSuggestionService service;

  @Test
  void returnsMockSuggestions() throws Exception {
    when(service.suggest("Ich muss die Präsentation vorbereiten und einkaufen."))
        .thenReturn(List.of(
            new AiTodoSuggestion("Präsentation vorbereiten", null, "Aus dem Freitext erkannt"),
            new AiTodoSuggestion("Einkaufen erledigen", null, "Aus dem Freitext erkannt")));

    mvc.perform(post("/api/ai/todo-suggestions")
            .contentType("application/json")
            .content("{\"text\":\"Ich muss die Präsentation vorbereiten und einkaufen.\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.suggestions", hasSize(2)))
        .andExpect(jsonPath("$.suggestions[0].title").value("Präsentation vorbereiten"));
  }

  @Test
  void rejectsBlankPrompt() throws Exception {
    mvc.perform(post("/api/ai/todo-suggestions")
            .contentType("application/json")
            .content("{\"text\":\"   \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }
}
