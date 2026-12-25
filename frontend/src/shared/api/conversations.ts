import { apiFetch } from './client';
import type { PageResponse } from './types';

export interface Conversation {
  id: number;
  contactId: number;
  contactName: string;
  channel: 'WHATSAPP' | 'EMAIL';
  status: 'OPEN' | 'CLOSED';
  assignedToUserId: number | null;
  lastMessageAt: string | null;
  createdAt: string;
}

export interface Message {
  id: number;
  conversationId: number;
  direction: 'INBOUND' | 'OUTBOUND';
  body: string;
  providerMessageId: string | null;
  deliveryStatus: 'QUEUED' | 'SENT' | 'DELIVERED' | 'READ' | 'FAILED';
  sentAt: string | null;
  receivedAt: string | null;
  createdAt: string;
}

export function listConversations(params: { channel?: string; status?: string; q?: string; page?: number; size?: number } = {}) {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => { if (value !== undefined && value !== '') search.set(key, String(value)); });
  return apiFetch<PageResponse<Conversation>>(`/api/v1/conversations${search.size ? `?${search}` : ''}`);
}

export function getConversation(id: number) {
  return apiFetch<Conversation>(`/api/v1/conversations/${id}`);
}

export function createConversation(contactId: number, channel: 'WHATSAPP' | 'EMAIL') {
  return apiFetch<Conversation>('/api/v1/conversations', { method: 'POST', body: JSON.stringify({ contactId, channel }) });
}

export function listMessages(conversationId: number, page = 0, size = 20) {
  return apiFetch<PageResponse<Message>>(`/api/v1/conversations/${conversationId}/messages?page=${page}&size=${size}`);
}

export function sendMessage(conversationId: number, body: string) {
  return apiFetch<Message>(`/api/v1/conversations/${conversationId}/messages`, { method: 'POST', body: JSON.stringify({ body }) });
}
