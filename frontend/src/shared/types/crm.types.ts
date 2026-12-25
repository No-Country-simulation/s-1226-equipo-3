export type UserRole = 'admin' | 'agent';
export type ContactType = 'lead' | 'client';
export type BackendContactType = 'LEAD' | 'CUSTOMER';
export type BackendUserRole = 'ADMIN' | 'AGENT';
export type MessageChannel = 'whatsapp' | 'email';
export type MessageDirection = 'inbound' | 'outbound';

export interface OrganizationSettings {
  funnelStatuses: string[];
  availableTags: string[];
  channels: {
    whatsapp: { connected: boolean; label: string };
    email: { connected: boolean; label: string };
  };
}

export interface Organization {
  id: string;
  name: string;
  slug: string;
  settings: OrganizationSettings;
}

export interface Company {
  id: number;
  name: string;
  slug: string;
  timezone: string;
}

export interface BackendContact {
  id: number;
  firstName: string;
  lastName: string | null;
  fullName: string;
  email: string | null;
  phone: string | null;
  company: string | null;
  notes: string | null;
  type: BackendContactType;
  stageId: number;
  commercialStatus: string;
  assignedToUserId: number | null;
  tags: Array<{ id: number; name: string }>;
  createdAt: string;
  updatedAt: string;
}

export interface InternalUser {
  id: string;
  organizationId: string;
  fullName: string;
  email: string;
  role: UserRole;
}

export interface Contact {
  id: string;
  organizationId: string;
  fullName: string;
  email: string;
  phone: string;
  type: ContactType;
  commercialStatus: string;
  assignedToUserId: string | null;
  tags: string[];
}

export interface Message {
  id: string;
  organizationId: string;
  contactId: string;
  channel: MessageChannel;
  direction: MessageDirection;
  body: string;
  createdAt: string;
}

export interface Task {
  id: string;
  organizationId: string;
  contactId: string;
  assignedToUserId: string;
  title: string;
  dueDate: string;
  completed: boolean;
}

export interface SavedContactView {
  id: string;
  organizationId: string;
  name: string;
  type: ContactType | 'all';
  status: string | null;
}
