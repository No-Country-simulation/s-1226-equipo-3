import { apiFetch } from './client';
import type { PageResponse } from './types';

export interface TagSummary {
  id: number;
  name: string;
}

export interface ContactResponse {
  id: number;
  firstName: string;
  lastName: string | null;
  fullName: string;
  email: string | null;
  phone: string | null;
  company: string | null;
  notes: string | null;
  type: 'LEAD' | 'CUSTOMER';
  stageId: number;
  commercialStatus: string;
  assignedToUserId: number | null;
  tags: TagSummary[];
  createdAt: string;
  updatedAt: string;
}

export interface ContactFilters {
  q?: string;
  type?: 'LEAD' | 'CUSTOMER';
  stageId?: number;
  tagId?: number;
  assignedTo?: number;
  page?: number;
  size?: number;
  sort?: string;
}

export interface ContactCreateRequest {
  firstName: string;
  lastName?: string;
  email?: string;
  phone?: string;
  company?: string;
  notes?: string;
  type: 'LEAD' | 'CUSTOMER';
  stageId: number;
  assignedToUserId?: number;
  tagIds?: number[];
}

export type ContactUpdateRequest = Partial<ContactCreateRequest>;

export function listContacts(filters: ContactFilters = {}): Promise<PageResponse<ContactResponse>> {
  const params = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') params.set(key, String(value));
  });
  return apiFetch<PageResponse<ContactResponse>>(`/api/v1/contacts${params.size ? `?${params}` : ''}`);
}

export function getContact(id: number): Promise<ContactResponse> {
  return apiFetch<ContactResponse>(`/api/v1/contacts/${id}`);
}

export function createContact(request: ContactCreateRequest): Promise<ContactResponse> {
  return apiFetch<ContactResponse>('/api/v1/contacts', {
    method: 'POST',
    body: JSON.stringify(request),
  });
}

export function updateContact(id: number, request: ContactUpdateRequest): Promise<ContactResponse> {
  return apiFetch<ContactResponse>(`/api/v1/contacts/${id}`, {
    method: 'PATCH',
    body: JSON.stringify(request),
  });
}

export function deleteContact(id: number): Promise<void> {
  return apiFetch<void>(`/api/v1/contacts/${id}`, { method: 'DELETE' });
}

export function addContactTags(id: number, tagIds: number[]): Promise<ContactResponse> {
  return apiFetch<ContactResponse>(`/api/v1/contacts/${id}/tags`, {
    method: 'POST',
    body: JSON.stringify({ tagIds }),
  });
}

export function removeContactTag(id: number, tagId: number): Promise<void> {
  return apiFetch<void>(`/api/v1/contacts/${id}/tags/${tagId}`, { method: 'DELETE' });
}
