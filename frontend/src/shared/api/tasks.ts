import { apiFetch } from './client';
import type { PageResponse } from './types';

export interface TaskResponse {
  id: number;
  title: string;
  description: string | null;
  contactId: number | null;
  assignedToUserId: number;
  createdByUserId: number;
  status: 'PENDING' | 'COMPLETED' | 'CANCELLED';
  dueAt: string | null;
  reminderAt: string | null;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface TaskCreateRequest {
  title: string;
  description?: string;
  contactId?: number;
  assignedToUserId: number;
  dueAt?: string;
  reminderAt?: string;
}

export function listTasks(page = 0, size = 20) {
  return apiFetch<PageResponse<TaskResponse>>(`/api/v1/tasks?page=${page}&size=${size}`);
}

export function createTask(request: TaskCreateRequest) {
  return apiFetch<TaskResponse>('/api/v1/tasks', { method: 'POST', body: JSON.stringify(request) });
}

export function completeTask(id: number) {
  return apiFetch<TaskResponse>(`/api/v1/tasks/${id}/complete`, { method: 'PATCH' });
}

export function deleteTask(id: number) {
  return apiFetch<void>(`/api/v1/tasks/${id}`, { method: 'DELETE' });
}

export function listDueReminders() {
  return apiFetch<TaskResponse[]>('/api/v1/reminders/due');
}
