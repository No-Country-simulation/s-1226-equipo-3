import { apiFetch } from './client';
import type { PageResponse } from './types';

export interface TaskResponse {
  id: number;
  title: string;
  description: string | null;
  contactId: number | null;
  contactName: string | null;
  contactCompany: string | null;
  contactType: string | null;
  contactStageName: string | null;
  assignedToUserId: number;
  assignedToName: string | null;
  createdByUserId: number;
  status: 'PENDING' | 'COMPLETED' | 'CANCELLED';
  dueAt: string | null;
  reminderAt: string | null;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
  suggestedChannel: string | null;
  origin: 'MANUAL' | 'AUTO';
  ruleKey: string | null;
  overdue: boolean | null;
  hasConversation: boolean | null;
}

export interface TaskCreateRequest {
  title: string;
  description?: string;
  contactId?: number;
  assignedToUserId: number;
  dueAt?: string;
  reminderAt?: string;
  suggestedChannel?: string;
  origin?: 'MANUAL' | 'AUTO';
  ruleKey?: string;
}

export interface TaskUpdateRequest {
  title?: string;
  description?: string;
  contactId?: number;
  assignedToUserId?: number;
  dueAt?: string;
  reminderAt?: string;
  status?: 'PENDING' | 'COMPLETED' | 'CANCELLED';
  suggestedChannel?: string;
  origin?: 'MANUAL' | 'AUTO';
  ruleKey?: string;
}

export interface TaskFilters {
  page?: number;
  size?: number;
  status?: string;
  assignedTo?: number;
  contactId?: number;
  origin?: string;
  overdue?: boolean;
  dueFrom?: string;
  dueTo?: string;
  q?: string;
}

export interface TaskSummary {
  overdue: number;
  today: number;
  upcoming: number;
  completed: number;
}

export function listTasks(filters: TaskFilters = {}) {
  const search = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') search.set(key, String(value));
  });
  return apiFetch<PageResponse<TaskResponse>>(`/api/v1/tasks${search.size ? `?${search}` : ''}`);
}

export function createTask(request: TaskCreateRequest) {
  return apiFetch<TaskResponse>('/api/v1/tasks', { method: 'POST', body: JSON.stringify(request) });
}

export function getTask(id: number) {
  return apiFetch<TaskResponse>(`/api/v1/tasks/${id}`);
}

export function updateTask(id: number, request: TaskUpdateRequest) {
  return apiFetch<TaskResponse>(`/api/v1/tasks/${id}`, { method: 'PATCH', body: JSON.stringify(request) });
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

export function taskSummary() {
  return apiFetch<TaskSummary>('/api/v1/tasks/summary');
}
