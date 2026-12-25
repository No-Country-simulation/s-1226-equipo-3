import { apiFetch } from './client';

export interface SavedView {
  id: number;
  userId: number;
  name: string;
  module: 'CONTACTS' | 'INBOX' | 'TASKS';
  filters: Record<string, unknown>;
  isShared: boolean;
  createdAt: string;
  updatedAt: string;
}

export function listSavedViews(module: 'CONTACTS' | 'INBOX' | 'TASKS' = 'CONTACTS') {
  return apiFetch<SavedView[]>(`/api/v1/saved-views?module=${module}`);
}

export function createSavedView(name: string, module: 'CONTACTS' | 'INBOX' | 'TASKS', filters: Record<string, unknown>, isShared = false) {
  return apiFetch<SavedView>('/api/v1/saved-views', { method: 'POST', body: JSON.stringify({ name, module, filters, isShared }) });
}

export function exportContactsCsv(urlParams = '') {
  const base = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
  return `${base}/api/v1/exports/contacts?format=csv${urlParams}`;
}
