package com.dotega.todo.ai.web;

import jakarta.validation.constraints.NotBlank;

public record AiSuggestionRequest(
    @NotBlank(message = "Bitte beschreibe deine Aufgaben")
    String text
) {
}
