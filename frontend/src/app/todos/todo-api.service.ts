import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateTodoRequest, Todo, UpdateTodoRequest } from './todo.model';
import { AiTodoSuggestion } from '../ai/ai-suggestion.model';

@Injectable({ providedIn: 'root' })
export class TodoApiService {
  private readonly todosUrl = '/api/todo-lists/default/todos';
  private readonly http = inject(HttpClient);

  listTodos(): Observable<Todo[]> {
    return this.http.get<Todo[]>(this.todosUrl);
  }

  createTodo(request: CreateTodoRequest): Observable<Todo> {
    return this.http.post<Todo>(this.todosUrl, request);
  }

  updateTodo(id: string, request: UpdateTodoRequest): Observable<Todo> {
    return this.http.patch<Todo>(`${this.todosUrl}/${id}`, request);
  }

  deleteTodo(id: string): Observable<void> {
    return this.http.delete<void>(`${this.todosUrl}/${id}`);
  }

  suggestTodos(text: string): Observable<{ suggestions: AiTodoSuggestion[] }> {
    return this.http.post<{ suggestions: AiTodoSuggestion[] }>('/api/ai/todo-suggestions', { text });
  }
}
