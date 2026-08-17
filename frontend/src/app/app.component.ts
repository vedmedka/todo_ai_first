import { Component } from '@angular/core';
import { TodoPageComponent } from './todos/todo-page.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [TodoPageComponent],
  template: '<app-todo-page />'
})
export class AppComponent {}
