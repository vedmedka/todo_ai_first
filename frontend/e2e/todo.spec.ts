import { test, expect } from '@playwright/test';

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
