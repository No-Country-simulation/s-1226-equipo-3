import { apiFetch } from './client';

export interface UserDirectoryResponse {
  id: number;
  fullName: string;
  email: string;
  role: string;
  active: boolean;
}

export function listUserDirectory() {
  return apiFetch<UserDirectoryResponse[]>('/api/v1/users/directory');
}
