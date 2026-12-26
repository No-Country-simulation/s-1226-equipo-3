import { apiFetch, getAccessToken } from './client';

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

export async function downloadContactsCsv(urlParams = '') {
  const base = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
  const headers = new Headers();
  const token = getAccessToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  const response = await fetch(`${base}/api/v1/exports/contacts?format=csv${urlParams}`, { headers });
  if (response.status === 401) {
    window.dispatchEvent(new CustomEvent('startup-crm:unauthorized'));
  }
  if (!response.ok) {
    throw new Error('No se pudo exportar los contactos a CSV');
  }
  const blob = await response.blob();
  const downloadUrl = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = downloadUrl;
  link.download = 'contactos.csv';
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(downloadUrl);
}
