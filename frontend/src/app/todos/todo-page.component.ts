import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TodoStore } from './todo-store.service';
import { Todo } from './todo.model';

@Component({
  selector: 'app-todo-page',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './todo-page.component.html',
  styleUrl: './todo-page.component.css'
})
export class TodoPageComponent implements OnInit {
  readonly store = inject(TodoStore);

  ngOnInit(): void {
    this.store.loadTodos();
  }

  trackTodo(_index: number, todo: Todo): string {
    return todo.id;
  }
}
