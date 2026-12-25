import { apiFetch, setAccessToken } from './client';
import type { CurrentUserResponse, LoginResponse } from './types';

export async function login(email: string, password: string): Promise<LoginResponse> {
  const response = await apiFetch<LoginResponse>('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });
  setAccessToken(response.accessToken);
  return response;
}

export function me(): Promise<CurrentUserResponse> {
  return apiFetch<CurrentUserResponse>('/api/v1/auth/me');
}

export function logout() {
  setAccessToken(null);
}
