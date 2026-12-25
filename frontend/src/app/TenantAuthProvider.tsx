import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { demoTenants } from './demoData';
import type { InternalUser, UserRole } from '../shared/types/crm.types';
import { login as loginApi, logout as logoutApi, me } from '../shared/api/auth';
import { setAccessToken } from '../shared/api/client';

interface TenantAuthContextValue {
  currentOrganization: (typeof demoTenants)[number]['organization'];
  currentUser: InternalUser;
  contacts: (typeof demoTenants)[number]['contacts'];
  messages: (typeof demoTenants)[number]['messages'];
  tasks: (typeof demoTenants)[number]['tasks'];
  savedViews: (typeof demoTenants)[number]['savedViews'];
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const TenantAuthContext = createContext<TenantAuthContextValue | null>(null);

const TOKEN_KEY = 'startup_crm_access_token';

export function TenantAuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [apiUser, setApiUser] = useState<InternalUser | null>(() => {
    const stored = localStorage.getItem('startup_crm_session');
    if (!stored) return null;
    try {
      return JSON.parse(stored) as InternalUser;
    } catch {
      return null;
    }
  });
  const [company, setCompany] = useState<{ id: number; name: string; slug: string } | null>(() => {
    const stored = localStorage.getItem('startup_crm_company');
    if (!stored) return null;
    try {
      return JSON.parse(stored);
    } catch {
      return null;
    }
  });

  useEffect(() => {
    setAccessToken(token);
  }, [token]);

  useEffect(() => {
    if (!token) return;
    me().catch(() => {
      logoutApi();
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem('startup_crm_session');
      localStorage.removeItem('startup_crm_company');
      setToken(null);
      setApiUser(null);
      setCompany(null);
    });

    const unauthorized = () => {
      logoutApi();
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem('startup_crm_session');
      localStorage.removeItem('startup_crm_company');
      setToken(null);
      setApiUser(null);
      setCompany(null);
    };
    window.addEventListener('startup-crm:unauthorized', unauthorized);
    return () => window.removeEventListener('startup-crm:unauthorized', unauthorized);
  }, [token]);

  const tenant = demoTenants[0];
  const isAuthenticated = Boolean(token && apiUser && company);

  const login = async (email: string, password: string) => {
    const response = await loginApi(email, password);
    const user: InternalUser = {
      id: String(response.user.id),
      organizationId: String(response.company.id),
      fullName: response.user.fullName,
      email: response.user.email,
      role: response.user.role === 'ADMIN' ? 'admin' : 'agent',
    };
    localStorage.setItem(TOKEN_KEY, response.accessToken);
    localStorage.setItem('startup_crm_session', JSON.stringify(user));
    localStorage.setItem('startup_crm_company', JSON.stringify(response.company));
    setToken(response.accessToken);
    setApiUser(user);
    setCompany(response.company);
  };

  const logout = () => {
    logoutApi();
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem('startup_crm_session');
    localStorage.removeItem('startup_crm_company');
    setToken(null);
    setApiUser(null);
    setCompany(null);
  };

  const currentUser = apiUser ?? {
    id: 'demo',
    organizationId: 'demo',
    fullName: 'Usuario demo',
    email: '',
    role: 'agent' as UserRole,
  };
  const currentOrganization = company
    ? { ...tenant.organization, id: String(company.id), name: company.name, slug: company.slug }
    : tenant.organization;

  const value = useMemo<TenantAuthContextValue>(
    () => ({
      currentOrganization,
      currentUser,
      contacts: tenant.contacts,
      messages: tenant.messages,
      tasks: tenant.tasks,
      savedViews: tenant.savedViews,
      isAuthenticated,
      login,
      logout,
    }),
    [isAuthenticated, currentOrganization, currentUser],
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
