export interface Todo {
  id: string;
  title: string;
  completed: boolean;
  dueDate: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTodoRequest {
  title: string;
  dueDate: string | null;
}

export interface UpdateTodoRequest {
  title?: string;
  completed?: boolean;
  dueDate?: string | null;
}
