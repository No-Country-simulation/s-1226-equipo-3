import {
  createContext,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { demoTenants } from './demoData';
import type { InternalUser, UserRole } from '../shared/types/crm.types';

interface TenantAuthContextValue {
  currentOrganization: (typeof demoTenants)[number]['organization'];
  currentUser: InternalUser;
  contacts: (typeof demoTenants)[number]['contacts'];
  messages: (typeof demoTenants)[number]['messages'];
  tasks: (typeof demoTenants)[number]['tasks'];
  savedViews: (typeof demoTenants)[number]['savedViews'];
  switchOrganization: (organizationId: string) => void;
  switchRole: (role: UserRole) => void;
}

const TenantAuthContext = createContext<TenantAuthContextValue | null>(null);

export function TenantAuthProvider({ children }: { children: ReactNode }) {
  const [organizationId, setOrganizationId] = useState(demoTenants[0].organization.id);
  const [role, setRole] = useState<UserRole>('admin');

  const tenant = demoTenants.find(({ organization }) => organization.id === organizationId);

  if (!tenant) {
    throw new Error(`No existe la empresa de desarrollo "${organizationId}".`);
  }

  const value = useMemo<TenantAuthContextValue>(
    () => ({
      currentOrganization: tenant.organization,
      currentUser: {
        id: tenant.organization.id === 'org-a' ? 'user-a' : 'user-b',
        organizationId: tenant.organization.id,
        fullName: role === 'admin' ? 'Alex Administrador' : 'Sam Agente',
        email: role === 'admin' ? 'admin@startupcrm.dev' : 'agente@startupcrm.dev',
        role,
      },
      contacts: tenant.contacts,
      messages: tenant.messages,
      tasks: tenant.tasks,
      savedViews: tenant.savedViews,
      switchOrganization: setOrganizationId,
      switchRole: setRole,
    }),
    [role, tenant],
  );

  return <TenantAuthContext.Provider value={value}>{children}</TenantAuthContext.Provider>;
}

export function useTenantAuth() {
  const context = useContext(TenantAuthContext);
  if (!context) {
    throw new Error('useTenantAuth debe usarse dentro de TenantAuthProvider.');
  }
  return context;
}
