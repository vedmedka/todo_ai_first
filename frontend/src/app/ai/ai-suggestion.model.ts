export interface AiTodoSuggestion {
  title: string;
  dueDate: string | null;
  reason: string | null;
}

export interface EditableAiTodoSuggestion extends AiTodoSuggestion {
  suggestionId: string;
  selected: boolean;
}
