import type { ProblemResponse } from './types';

export class ApiError extends Error {
  constructor(public problem: ProblemResponse) {
    super(problem.detail || problem.title || 'API request failed');
    this.name = 'ApiError';
  }
}

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');

let accessToken: string | null = null;

export function setAccessToken(token: string | null) {
  accessToken = token;
}

export function getAccessToken() {
  return accessToken;
}

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (accessToken) {
    headers.set('Authorization', `Bearer ${accessToken}`);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, { ...init, headers });
  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const data = text ? JSON.parse(text) : undefined;
  if (!response.ok) {
    const problem = data as ProblemResponse;
    if (response.status === 401) {
      window.dispatchEvent(new CustomEvent('startup-crm:unauthorized'));
    }
    if (response.status === 403) {
      window.dispatchEvent(new CustomEvent('startup-crm:forbidden', { detail: problem }));
    }
    throw new ApiError(problem);
  }
  return data as T;
}
