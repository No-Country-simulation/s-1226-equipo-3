import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import type { InternalUser } from '../shared/types/crm.types';
import { login as loginApi, logout as logoutApi, me } from '../shared/api/auth';
import { setAccessToken } from '../shared/api/client';

interface TenantAuthContextValue {
  currentOrganization: { id: string; name: string; slug: string };
  currentUser: InternalUser;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const TenantAuthContext = createContext<TenantAuthContextValue | null>(null);
const TOKEN_KEY = 'startup_crm_access_token';

export function TenantAuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => {
    const storedToken = localStorage.getItem(TOKEN_KEY);
    setAccessToken(storedToken);
    return storedToken;
  });
  const [apiUser, setApiUser] = useState<InternalUser | null>(() => {
    const stored = localStorage.getItem('startup_crm_session');
    if (!stored) return null;
    try { return JSON.parse(stored) as InternalUser; } catch { return null; }
  });
  const [company, setCompany] = useState<{ id: number; name: string; slug: string } | null>(() => {
    const stored = localStorage.getItem('startup_crm_company');
    if (!stored) return null;
    try { return JSON.parse(stored); } catch { return null; }
  });

  useEffect(() => { setAccessToken(token); }, [token]);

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
    setAccessToken(response.accessToken);
    setToken(response.accessToken);
    setApiUser(user);
    setCompany(response.company);
  };

  const logout = () => {
    logoutApi();
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem('startup_crm_session');
    localStorage.removeItem('startup_crm_company');
    setAccessToken(null);
    setToken(null);
    setApiUser(null);
    setCompany(null);
  };

  const currentUser = apiUser ?? { id: '0', organizationId: '0', fullName: '', email: '', role: 'agent' as const };
  const currentOrganization = company ? { id: String(company.id), name: company.name, slug: company.slug } : { id: '0', name: '', slug: '' };

  const value = useMemo<TenantAuthContextValue>(() => ({ currentOrganization, currentUser, isAuthenticated, login, logout }), [isAuthenticated, currentOrganization, currentUser]);
  return <TenantAuthContext.Provider value={value}>{children}</TenantAuthContext.Provider>;
}

export function useTenantAuth() {
  const context = useContext(TenantAuthContext);
  if (!context) throw new Error('useTenantAuth debe usarse dentro de TenantAuthProvider.');
  return context;
}