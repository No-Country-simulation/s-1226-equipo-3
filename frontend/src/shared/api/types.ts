export interface ProblemResponse {
  type: string;
  title: string;
  status: number;
  detail: string;
  instance: string;
  code: string;
  errors: Array<{ field: string; message: string }>;
  traceId: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface AuthUser {
  id: number;
  email: string;
  fullName: string;
  role: 'ADMIN' | 'AGENT';
}

export interface CompanySummary {
  id: number;
  name: string;
  slug: string;
  timezone: string;
}

export interface LoginResponse {
  accessToken: string;
  expiresIn: number;
  user: AuthUser;
  company: CompanySummary;
}

export interface CurrentUserResponse {
  user: AuthUser;
  company: CompanySummary;
}
