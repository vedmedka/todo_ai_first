package com.dotega.todo.todos.domain;

public class InvalidTodoException extends RuntimeException {
  public InvalidTodoException(String message) {
    super(message);
  }
}
