import { test, expect } from '@playwright/test';

test.beforeEach(async ({ request }) => {
  const existing = await request.get('http://localhost:8080/api/todo-lists/default/todos');
  if (existing.ok()) {
    for (const todo of await existing.json()) {
      await request.delete(`http://localhost:8080/api/todo-lists/default/todos/${todo.id}`);
    }
  }
});

test('shows the todo workspace', async ({ page }) => {
  await page.goto('/');

  await expect(page.getByRole('heading', { name: 'Todos' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Manuell' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'KI-Brainstorming' })).toBeVisible();
});

test('shows ai brainstorming form', async ({ page }) => {
  await page.goto('/');

  await page.getByRole('button', { name: 'KI-Brainstorming' }).click();

  await expect(page.getByLabel('Beschreibe, was du erledigen musst')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Todos erstellen' })).toBeVisible();
});

test('creates edits completes reopens and deletes a todo', async ({ page }) => {
  await page.goto('/');

  await page.getByPlaceholder('Neues Todo hinzufügen').fill('Einkaufen');
  await page.getByRole('button', { name: 'Hinzufügen' }).click();

  const row = page.getByTestId('todo-item').filter({ hasText: 'Einkaufen' });
  await expect(row).toBeVisible();

  await row.getByRole('button', { name: 'Einkaufen' }).click();
  await page.getByLabel('Todo Titel bearbeiten').fill('Lebensmittel einkaufen');
  await page.getByLabel('Todo Titel bearbeiten').press('Enter');
  await expect(page.getByTestId('todo-item').filter({ hasText: 'Lebensmittel einkaufen' })).toBeVisible();

  await page.getByLabel('Todo erledigen').check();
  await expect(page.getByTestId('todo-item').filter({ hasText: 'Lebensmittel einkaufen' })).toHaveAttribute('data-status', 'done');

  await page.getByLabel('Todo wieder öffnen').uncheck();
  await expect(page.getByTestId('todo-item').filter({ hasText: 'Lebensmittel einkaufen' })).toHaveAttribute('data-status', 'active');

  await page.getByRole('button', { name: 'Todo löschen' }).click();
  await expect(page.getByTestId('todo-item')).toHaveCount(0);
});

test('generates mock ai suggestions and accepts selected todos', async ({ page }) => {
  await page.goto('/');

  await page.getByRole('button', { name: 'KI-Brainstorming' }).click();
  await page.getByLabel('Beschreibe, was du erledigen musst').fill('Ich muss die Präsentation vorbereiten und einkaufen.');
  await page.getByRole('button', { name: 'Todos erstellen' }).click();

  await expect(page.getByLabel('Vorschlag Titel').first()).toHaveValue('Präsentation vorbereiten');
  await expect(page.getByLabel('Vorschlag Titel').nth(1)).toHaveValue('Einkaufen erledigen');

  await page.getByRole('button', { name: 'Ausgewählte übernehmen' }).click();

  await expect(page.getByTestId('todo-item').filter({ hasText: 'Präsentation vorbereiten' })).toBeVisible();
  await expect(page.getByTestId('todo-item').filter({ hasText: 'Einkaufen erledigen' })).toBeVisible();
});
