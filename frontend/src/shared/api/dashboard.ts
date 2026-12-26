import { apiFetch, getAccessToken } from './client';

export interface DashboardSummary {
  activeContacts: number;
  leads: number;
  customers: number;
  messagesSent: number;
  responseRate: number;
  overdueTasks: number;
  messagesWhatsappSent: number;
  messagesWhatsappReceived: number;
  messagesEmailSent: number;
  messagesEmailReceived: number;
  firstResponseMinutes: number;
  slaTargetMinutes: number;
  conversionRate: number;
  onTimeTasksRate: number;
}

export interface FunnelCount {
  stageId: number;
  name: string;
  count: number;
}

export interface MessagesSeriesPoint {
  date: string;
  series: Record<string, number>;
}

export interface AgentPerformanceRow {
  userId: number;
  name: string;
  role: string;
  assignedContacts: number;
  messagesSent: number;
  responseRate: number;
  onTimeTasksRate: number;
}

export interface DashboardFilters {
  from?: string;
  to?: string;
  agentId?: number;
  channel?: string;
}

export function dashboardSummary() {
  return apiFetch<DashboardSummary>('/api/v1/dashboard/summary');
}

export function dashboardFunnel() {
  return apiFetch<FunnelCount[]>('/api/v1/dashboard/funnel');
}

export function dashboardMessagesSeries(filters: DashboardFilters = {}) {
  const search = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => { if (value !== undefined && value !== '') search.set(key, String(value)); });
  return apiFetch<MessagesSeriesPoint[]>(`/api/v1/dashboard/messages-series${search.size ? `?${search}` : ''}`);
}

export function dashboardAgentsPerformance(filters: DashboardFilters = {}) {
  const search = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => { if (value !== undefined && value !== '') search.set(key, String(value)); });
  return apiFetch<AgentPerformanceRow[]>(`/api/v1/dashboard/agents-performance${search.size ? `?${search}` : ''}`);
}

export async function dashboardExport(format = 'csv') {
  const token = getAccessToken();
  const headers = new Headers();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  const response = await fetch(`/api/v1/dashboard/export?format=${format}`, { method: 'GET', headers });
  if (!response.ok) {
    throw new Error('No se pudo exportar el reporte');
  }
  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `reporte-startup-crm.${format}`;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(url);
}
