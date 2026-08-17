package com.dotega.todo.ai.web;

import com.dotega.todo.ai.application.AiSuggestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiSuggestionController {
  private final AiSuggestionService service;

  public AiSuggestionController(AiSuggestionService service) {
    this.service = service;
  }

  @PostMapping("/todo-suggestions")
  public AiSuggestionResponse suggest(@Valid @RequestBody AiSuggestionRequest request) {
    return AiSuggestionResponse.from(service.suggest(request.text()));
  }
}
