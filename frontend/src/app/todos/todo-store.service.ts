import { Injectable, computed, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { EditableAiTodoSuggestion } from '../ai/ai-suggestion.model';
import { TodoApiService } from './todo-api.service';
import { Todo } from './todo.model';

type Mode = 'manual' | 'ai';

@Injectable({ providedIn: 'root' })
export class TodoStore {
  private readonly api = inject(TodoApiService);

  readonly todos = signal<Todo[]>([]);
  readonly mode = signal<Mode>('manual');
  readonly newTitle = signal('');
  readonly newDueDate = signal<string | null>(null);
  readonly promptText = signal('');
  readonly suggestions = signal<EditableAiTodoSuggestion[]>([]);
  readonly errorMessage = signal<string | null>(null);
  readonly loadingTodos = signal(false);
  readonly aiLoading = signal(false);
  readonly pendingIds = signal<Set<string>>(new Set());
  readonly editingId = signal<string | null>(null);
  readonly editTitle = signal('');

  readonly openTodos = computed(() => this.todos().filter((todo) => !todo.completed));
  readonly completedTodos = computed(() => this.todos().filter((todo) => todo.completed));
  readonly progressText = computed(() => `${this.openTodos().length} offen / ${this.completedTodos().length} erledigt`);
  readonly selectedSuggestions = computed(() => this.suggestions().filter((suggestion) => suggestion.selected));

  loadTodos(): void {
    this.loadingTodos.set(true);
    this.api.listTodos().pipe(finalize(() => this.loadingTodos.set(false))).subscribe({
      next: (todos) => this.todos.set(todos),
      error: () => this.errorMessage.set('Todos konnten nicht geladen werden.')
    });
  }

  setMode(mode: Mode): void {
    this.mode.set(mode);
    this.errorMessage.set(null);
  }

  createTodo(): void {
    const title = this.newTitle().trim();
    if (!title) {
      this.errorMessage.set('Bitte gib einen Titel ein');
      return;
    }
    this.api.createTodo({ title, dueDate: this.newDueDate() }).subscribe({
      next: (todo) => {
        this.todos.set([todo, ...this.todos()]);
        this.newTitle.set('');
        this.newDueDate.set(null);
        this.errorMessage.set(null);
      },
      error: () => this.errorMessage.set('Todo konnte nicht erstellt werden.')
    });
  }

  toggleTodo(todo: Todo): void {
    this.markPending(todo.id, true);
    this.api.updateTodo(todo.id, { completed: !todo.completed }).pipe(finalize(() => this.markPending(todo.id, false))).subscribe({
      next: (updated) => this.replaceTodo(updated),
      error: () => this.errorMessage.set('Todo konnte nicht aktualisiert werden.')
    });
  }

  startEditing(todo: Todo): void {
    this.editingId.set(todo.id);
    this.editTitle.set(todo.title);
  }

  cancelEditing(): void {
    this.editingId.set(null);
    this.editTitle.set('');
  }

  saveEditing(todo: Todo): void {
    const title = this.editTitle().trim();
    if (!title) {
      this.errorMessage.set('Titel darf nicht leer sein');
      return;
    }
    this.markPending(todo.id, true);
    this.api.updateTodo(todo.id, { title }).pipe(finalize(() => this.markPending(todo.id, false))).subscribe({
      next: (updated) => {
        this.replaceTodo(updated);
        this.cancelEditing();
      },
      error: () => this.errorMessage.set('Todo konnte nicht aktualisiert werden.')
    });
  }

  deleteTodo(todo: Todo): void {
    this.markPending(todo.id, true);
    this.api.deleteTodo(todo.id).pipe(finalize(() => this.markPending(todo.id, false))).subscribe({
      next: () => this.todos.set(this.todos().filter((item) => item.id !== todo.id)),
      error: () => this.errorMessage.set('Todo konnte nicht gelöscht werden.')
    });
  }

  generateSuggestions(): void {
    const text = this.promptText().trim();
    if (!text) {
      this.errorMessage.set('Bitte beschreibe deine Aufgaben');
      return;
    }
    this.aiLoading.set(true);
    this.api.suggestTodos(text).pipe(finalize(() => this.aiLoading.set(false))).subscribe({
      next: (response) => {
        this.suggestions.set(response.suggestions.map((suggestion, index) => ({
          ...suggestion,
          suggestionId: `suggestion-${Date.now()}-${index}`,
          selected: true
        })));
        this.errorMessage.set(null);
      },
      error: () => this.errorMessage.set('KI-Vorschläge konnten nicht erstellt werden. Bitte versuche es erneut.')
    });
  }

  updateSuggestion(id: string, patch: Partial<EditableAiTodoSuggestion>): void {
    this.suggestions.set(this.suggestions().map((suggestion) =>
      suggestion.suggestionId === id ? { ...suggestion, ...patch } : suggestion));
  }

  selectAllSuggestions(): void {
    this.suggestions.set(this.suggestions().map((suggestion) => ({ ...suggestion, selected: true })));
  }

  discardSuggestions(): void {
    this.suggestions.set([]);
  }

  acceptSelectedSuggestions(): void {
    for (const suggestion of this.selectedSuggestions()) {
      const title = suggestion.title.trim();
      if (title) {
        this.api.createTodo({ title, dueDate: suggestion.dueDate }).subscribe({
          next: (todo) => this.todos.set([todo, ...this.todos()]),
          error: () => this.errorMessage.set('Ein KI-Todo konnte nicht übernommen werden.')
        });
      }
    }
    this.suggestions.set([]);
  }

  isPending(id: string): boolean {
    return this.pendingIds().has(id);
  }

  private replaceTodo(updated: Todo): void {
    this.todos.set(this.todos().map((todo) => todo.id === updated.id ? updated : todo));
  }

  private markPending(id: string, pending: boolean): void {
    const next = new Set(this.pendingIds());
    if (pending) {
      next.add(id);
    } else {
      next.delete(id);
    }
    this.pendingIds.set(next);
  }
}
