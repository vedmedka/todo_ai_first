package com.dotega.todo.common;

import com.dotega.todo.ai.application.AiSuggestionException;
import com.dotega.todo.todos.application.TodoNotFoundException;
import com.dotega.todo.todos.domain.InvalidTodoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(InvalidTodoException.class)
  ResponseEntity<ApiError> invalidTodo(InvalidTodoException exception) {
    return ResponseEntity.badRequest().body(ApiError.of("invalid_todo", exception.getMessage()));
  }

  @ExceptionHandler(TodoNotFoundException.class)
  ResponseEntity<ApiError> todoNotFound(TodoNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError.of("todo_not_found", exception.getMessage()));
  }

  @ExceptionHandler(AiSuggestionException.class)
  ResponseEntity<ApiError> aiSuggestion(AiSuggestionException exception) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiError.of("ai_suggestion_failed", exception.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiError> validation(MethodArgumentNotValidException exception) {
    Map<String, String> details = exception.getBindingResult().getFieldErrors().stream()
        .collect(java.util.stream.Collectors.toMap(
            error -> error.getField(),
            error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
            (left, right) -> left));
    return ResponseEntity.badRequest().body(new ApiError("validation_failed", "Validation failed", details));
  }
}
