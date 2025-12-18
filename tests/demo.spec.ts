import { test, expect } from '@playwright/test';
import path from 'path';
import { pathToFileURL } from 'url';

const demoPageUrl = () =>
  pathToFileURL(path.resolve(__dirname, '..', 'docs', 'demo', 'index.html')).href;

test.describe('Demo marketing snapshot', () => {
  test('shows hero CTA and highlights', async ({ page }) => {
    await page.goto(demoPageUrl());

    await expect(page.getByRole('heading', { name: 'PhotoClean Assistant' })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Preview demo flow' })).toHaveAttribute('href', '#demo-flow');
    await expect(page.getByTestId('card-storage')).toContainText('58 GB');
    await expect(page.getByTestId('card-actions')).toContainText('Duplicate groups');
  });

  test('cleanup snapshot exposes CTA', async ({ page }) => {
    await page.goto(demoPageUrl());

    const clusterCard = page.getByTestId('cluster-card');
    await expect(clusterCard).toContainText('Group 12');
    await expect(clusterCard.getByRole('button', { name: 'Open cleanup assistant' })).toBeVisible();
  });

  test('cleanup assistant modal requires all confirmations', async ({ page }) => {
    await page.goto(demoPageUrl());

    await page.getByTestId('cleanup-cta').click();
    const dialog = page.getByRole('dialog');
    await expect(dialog).toBeVisible();

    const markButton = dialog.getByRole('button', { name: 'Mark as cleaned' });
    await expect(markButton).toBeDisabled();

    const checkboxes = dialog.locator('[data-cleanup-checkbox]');
    await checkboxes.nth(0).check();
    await expect(markButton).toBeDisabled();
    await checkboxes.nth(1).check();
    await expect(markButton).toBeEnabled();

    await markButton.click();
    await expect(page.getByTestId('cleanup-status')).toHaveText(/marked as cleaned/i);
  });

  test('scan progress simulation updates label', async ({ page }) => {
    await page.goto(demoPageUrl());

    const label = page.getByTestId('scan-label');
    await expect(label).toHaveText(/68%/);
    await page.getByTestId('card-scan').getByRole('button', { name: /simulate next stage/i }).click();
    await expect(label).toHaveText(/95%/);
    await page.getByTestId('card-scan').getByRole('button', { name: /simulate next stage/i }).click();
    await expect(label).toHaveText(/100%/);
  });
});
