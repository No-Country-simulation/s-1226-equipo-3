import { apiFetch } from './client';

export interface DashboardSummary {
  activeContacts: number;
  leads: number;
  customers: number;
  messagesSent: number;
  responseRate: number;
  overdueTasks: number;
}

export interface FunnelCount {
  stageId: number;
  name: string;
  count: number;
}

export function dashboardSummary() {
  return apiFetch<DashboardSummary>('/api/v1/dashboard/summary');
}

export function dashboardFunnel() {
  return apiFetch<FunnelCount[]>('/api/v1/dashboard/funnel');
}
