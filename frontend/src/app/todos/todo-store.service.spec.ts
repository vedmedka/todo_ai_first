import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { TodoApiService } from './todo-api.service';
import { TodoStore } from './todo-store.service';
import { Todo } from './todo.model';

describe('TodoStore', () => {
  let api: jasmine.SpyObj<TodoApiService>;
  let store: TodoStore;

  const todo: Todo = {
    id: 'todo-1',
    title: 'Einkaufen',
    completed: false,
    dueDate: null,
    createdAt: '2026-08-17T10:00:00Z',
    updatedAt: '2026-08-17T10:00:00Z'
  };

  beforeEach(() => {
    api = jasmine.createSpyObj<TodoApiService>('TodoApiService', [
      'listTodos',
      'createTodo',
      'updateTodo',
      'deleteTodo',
      'suggestTodos'
    ]);

    TestBed.configureTestingModule({
      providers: [
        TodoStore,
        { provide: TodoApiService, useValue: api }
      ]
    });

    store = TestBed.inject(TodoStore);
  });

  it('loads todos and exposes open progress', () => {
    api.listTodos.and.returnValue(of([todo]));

    store.loadTodos();

    expect(store.openTodos()).toEqual([todo]);
    expect(store.progressText()).toBe('1 offen / 0 erledigt');
  });

  it('rejects blank manual todo without api call', () => {
    store.newTitle.set('   ');

    store.createTodo();

    expect(api.createTodo).not.toHaveBeenCalled();
    expect(store.errorMessage()).toBe('Bitte gib einen Titel ein');
  });

  it('creates manual todo and clears input', () => {
    api.createTodo.and.returnValue(of(todo));
    store.newTitle.set('Einkaufen');

    store.createTodo();

    expect(store.todos()).toEqual([todo]);
    expect(store.newTitle()).toBe('');
  });

  it('shows create error when api fails', () => {
    api.createTodo.and.returnValue(throwError(() => new Error('failed')));
    store.newTitle.set('Einkaufen');

    store.createTodo();

    expect(store.errorMessage()).toBe('Todo konnte nicht erstellt werden.');
  });

  it('toggles todo completion', () => {
    const completed: Todo = { ...todo, completed: true };
    api.updateTodo.and.returnValue(of(completed));
    store.todos.set([todo]);

    store.toggleTodo(todo);

    expect(api.updateTodo).toHaveBeenCalledOnceWith('todo-1', { completed: true });
    expect(store.todos()).toEqual([completed]);
  });

  it('starts, saves and cancels inline editing', () => {
    const updated: Todo = { ...todo, title: 'Neue Aufgabe' };
    api.updateTodo.and.returnValue(of(updated));
    store.todos.set([todo]);

    store.startEditing(todo);
    expect(store.editingId()).toBe('todo-1');

    store.editTitle.set('Neue Aufgabe');
    store.saveEditing(todo);

    expect(api.updateTodo).toHaveBeenCalledOnceWith('todo-1', { title: 'Neue Aufgabe' });
    expect(store.todos()).toEqual([updated]);
    expect(store.editingId()).toBeNull();

    store.startEditing(updated);
    store.cancelEditing();
    expect(store.editingId()).toBeNull();
  });

  it('rejects blank edited title', () => {
    store.editTitle.set('   ');

    store.saveEditing(todo);

    expect(api.updateTodo).not.toHaveBeenCalled();
    expect(store.errorMessage()).toBe('Titel darf nicht leer sein');
  });

  it('deletes todo after backend success', () => {
    api.deleteTodo.and.returnValue(of(undefined));
    store.todos.set([todo]);

    store.deleteTodo(todo);

    expect(api.deleteTodo).toHaveBeenCalledOnceWith('todo-1');
    expect(store.todos()).toEqual([]);
  });

  it('keeps ai prompt when generation fails', () => {
    api.suggestTodos.and.returnValue(throwError(() => new Error('failed')));
    store.promptText.set('Plane meine Woche');

    store.generateSuggestions();

    expect(store.promptText()).toBe('Plane meine Woche');
    expect(store.errorMessage()).toContain('KI-Vorschläge');
  });

  it('rejects blank ai prompt without api call', () => {
    store.promptText.set(' ');

    store.generateSuggestions();

    expect(api.suggestTodos).not.toHaveBeenCalled();
    expect(store.errorMessage()).toBe('Bitte beschreibe deine Aufgaben');
  });

  it('loads ai suggestions as editable selected previews', () => {
    api.suggestTodos.and.returnValue(of({
      suggestions: [{ title: 'Präsentation vorbereiten', dueDate: null, reason: 'Text' }]
    }));
    store.promptText.set('Präsentation');

    store.generateSuggestions();

    expect(store.suggestions()[0].title).toBe('Präsentation vorbereiten');
    expect(store.suggestions()[0].selected).toBeTrue();
  });

  it('updates, selects and discards suggestions', () => {
    store.suggestions.set([
      { suggestionId: 's1', title: 'A', dueDate: null, reason: null, selected: false }
    ]);

    store.updateSuggestion('s1', { title: 'B' });
    expect(store.suggestions()[0].title).toBe('B');

    store.selectAllSuggestions();
    expect(store.suggestions()[0].selected).toBeTrue();

    store.discardSuggestions();
    expect(store.suggestions()).toEqual([]);
  });

  it('accepts only selected ai suggestions', () => {
    const created: Todo = { ...todo, id: 'todo-2', title: 'Präsentation vorbereiten' };
    api.createTodo.and.returnValue(of(created));
    store.suggestions.set([
      { suggestionId: 's1', title: 'Präsentation vorbereiten', dueDate: null, reason: null, selected: true },
      { suggestionId: 's2', title: 'Ignorieren', dueDate: null, reason: null, selected: false }
    ]);

    store.acceptSelectedSuggestions();

    expect(api.createTodo).toHaveBeenCalledOnceWith({ title: 'Präsentation vorbereiten', dueDate: null });
    expect(store.todos()).toEqual([created]);
  });
});
