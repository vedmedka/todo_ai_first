import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TodoApiService } from './todo-api.service';

describe('TodoApiService', () => {
  let service: TodoApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(TodoApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lists default inbox todos', () => {
    service.listTodos().subscribe((todos) => expect(todos).toEqual([]));

    const request = http.expectOne('/api/todo-lists/default/todos');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('creates todo', () => {
    service.createTodo({ title: 'Einkaufen', dueDate: null }).subscribe();

    const request = http.expectOne('/api/todo-lists/default/todos');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ title: 'Einkaufen', dueDate: null });
    request.flush({});
  });

  it('updates todo', () => {
    service.updateTodo('todo-1', { completed: true }).subscribe();

    const request = http.expectOne('/api/todo-lists/default/todos/todo-1');
    expect(request.request.method).toBe('PATCH');
    request.flush({});
  });

  it('deletes todo', () => {
    service.deleteTodo('todo-1').subscribe();

    const request = http.expectOne('/api/todo-lists/default/todos/todo-1');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });

  it('requests ai suggestions', () => {
    service.suggestTodos('Plane meine Woche').subscribe();

    const request = http.expectOne('/api/ai/todo-suggestions');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ text: 'Plane meine Woche' });
    request.flush({ suggestions: [] });
  });
});
