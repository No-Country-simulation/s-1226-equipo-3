export type UserRole = 'admin' | 'agent';
export type ContactType = 'lead' | 'client';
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
