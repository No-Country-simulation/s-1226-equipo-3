import { apiFetch } from './client';
import type { PageResponse } from './types';

export interface FunnelStage {
  id: number;
  name: string;
  position: number;
  isWon: boolean;
  isLost: boolean;
  isActive: boolean;
}

export interface TagResponse {
  id: number;
  name: string;
  color: string;
}

export interface UserResponse {
  id: number;
  email: string;
  fullName: string;
  role: 'ADMIN' | 'AGENT';
  active: boolean;
}

export function listFunnelStages(): Promise<FunnelStage[]> {
  return apiFetch<FunnelStage[]>('/api/v1/funnel-stages');
}

export function listTags(q = ''): Promise<PageResponse<TagResponse>> {
  const params = new URLSearchParams({ page: '0', size: '100' });
  if (q) params.set('q', q);
  return apiFetch<PageResponse<TagResponse>>(`/api/v1/tags?${params}`);
}

export function listUsers(search = ''): Promise<PageResponse<UserResponse>> {
  const params = new URLSearchParams({ page: '0', size: '100' });
  if (search) params.set('search', search);
  return apiFetch<PageResponse<UserResponse>>(`/api/v1/users?${params}`);
}
