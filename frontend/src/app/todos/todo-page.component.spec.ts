import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { of } from 'rxjs';
import { TodoApiService } from './todo-api.service';
import { TodoPageComponent } from './todo-page.component';

describe('TodoPageComponent', () => {
  let fixture: ComponentFixture<TodoPageComponent>;
  let api: jasmine.SpyObj<TodoApiService>;

  beforeEach(async () => {
    api = jasmine.createSpyObj<TodoApiService>('TodoApiService', ['listTodos', 'createTodo', 'updateTodo', 'deleteTodo', 'suggestTodos']);
    api.listTodos.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [TodoPageComponent],
      providers: [
        provideHttpClient(),
        { provide: TodoApiService, useValue: api }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TodoPageComponent);
    fixture.detectChanges();
  });

  it('renders the manual creation controls', () => {
    const element: HTMLElement = fixture.nativeElement;

    expect(element.querySelector('h1')?.textContent).toContain('Todos');
    expect(element.textContent).toContain('Manuell');
    expect(element.textContent).toContain('KI-Brainstorming');
    expect(element.querySelector('input[placeholder="Neues Todo hinzufügen"]')).not.toBeNull();
  });

  it('switches to ai brainstorming controls', () => {
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    const button = buttons.find((candidate) => candidate.textContent?.includes('KI-Brainstorming')) as HTMLButtonElement;

    button.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Beschreibe, was du erledigen musst');
  });

  it('tracks todos by id', () => {
    expect(fixture.componentInstance.trackTodo(0, {
      id: 'todo-1',
      title: 'Einkaufen',
      completed: false,
      dueDate: null,
      createdAt: '2026-08-17T10:00:00Z',
      updatedAt: '2026-08-17T10:00:00Z'
    })).toBe('todo-1');
  });
});
