import {
  BarChart3,
  CheckSquare2,
  ChevronDown,
  ContactRound,
  Inbox,
  LayoutDashboard,
  Settings2,
  UsersRound,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { listConversations } from '../../shared/api/conversations';

const baseLink =
  'group flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors';

export function Sidebar() {
  const { currentUser } = useTenantAuth();
  const { pathname } = useLocation();
  const [conversationCount, setConversationCount] = useState(0);

  useEffect(() => {
    listConversations({ page: 0, size: 1 })
      .then((result) => setConversationCount(result.totalElements))
      .catch(() => setConversationCount(0));
  }, [pathname]);

  return (
    <>
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-64 flex-col border-r border-slate-200 bg-white lg:flex">
        <div className="flex h-[76px] items-center gap-3 border-b border-slate-100 px-6">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-600 to-cyan-500 text-white shadow-sm shadow-blue-200">
            <LayoutDashboard size={19} strokeWidth={2.2} />
          </div>
          <div>
            <p className="text-sm font-bold tracking-tight text-slate-900">Startup CRM</p>
            <p className="text-[11px] text-slate-400">Sales workspace</p>
          </div>
        </div>
        <nav className="flex-1 space-y-7 overflow-y-auto px-4 py-6">
          <div>
            <p className="mb-2 px-3 text-[10px] font-bold uppercase tracking-[0.14em] text-slate-400">Workspace</p>
            <NavLink to="/inbox" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
              <Inbox size={18} /> Bandeja <span className="ml-auto rounded-full bg-blue-100 px-2 py-0.5 text-[10px] font-bold text-blue-700">{conversationCount}</span>
            </NavLink>
            <p className="mb-1 mt-2 px-3 pt-1 text-[10px] font-bold uppercase tracking-[0.14em] text-slate-400">Contactos</p>
            <NavLink to="/contacts/leads" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
              <ContactRound size={18} /> Leads
            </NavLink>
            <NavLink to="/contacts/clients" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
              <UsersRound size={18} /> Clientes
            </NavLink>
            <NavLink to="/tasks" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
              <CheckSquare2 size={18} /> Tareas y seguimientos
            </NavLink>
          </div>

          {currentUser.role === 'admin' && (
            <div>
              <p className="mb-2 px-3 text-[10px] font-bold uppercase tracking-[0.14em] text-slate-400">Administración</p>
              <NavLink to="/analytics" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
                <BarChart3 size={18} /> Métricas generales
              </NavLink>
              <NavLink to="/settings" className={({ isActive }) => `${baseLink} ${isActive ? 'bg-blue-50 text-blue-700' : 'text-slate-600 hover:bg-slate-50'}`}>
                <Settings2 size={18} /> Configuración
                <ChevronDown size={15} className="ml-auto -rotate-90 text-slate-400" />
              </NavLink>
            </div>
          )}
        </nav>
        <div className="border-t border-slate-100 p-4">
          <div className="flex items-center gap-3 rounded-xl bg-slate-50 p-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-full bg-cyan-100 text-xs font-bold text-cyan-800">
              {currentUser.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}
            </div>
            <div className="min-w-0">
              <p className="truncate text-xs font-semibold text-slate-800">{currentUser.fullName}</p>
              <p className="text-[11px] text-slate-500">{currentUser.role === 'admin' ? 'Administrador' : 'Agente comercial'}</p>
            </div>
          </div>
        </div>
      </aside>
      <nav aria-label="Navegación principal" className="fixed inset-x-0 bottom-0 z-30 flex overflow-x-auto border-t border-slate-200 bg-white/95 px-1 pb-[env(safe-area-inset-bottom)] pt-1 backdrop-blur lg:hidden">
        {[
          { to: '/inbox', label: 'Bandeja', icon: Inbox },
          { to: '/contacts/leads', label: 'Leads', icon: ContactRound },
          { to: '/contacts/clients', label: 'Clientes', icon: UsersRound },
          { to: '/tasks', label: 'Tareas', icon: CheckSquare2 },
          ...(currentUser.role === 'admin' ? [
            { to: '/analytics', label: 'Métricas', icon: BarChart3 },
            { to: '/settings', label: 'Ajustes', icon: Settings2 },
          ] : []),
        ].map(({ to, label, icon: Icon }) => (
          <NavLink key={to} to={to} className={({ isActive }) => `flex min-w-[62px] flex-1 flex-col items-center gap-1 px-2 py-2 text-[10px] font-medium ${isActive ? 'text-blue-700' : 'text-slate-500'}`}>
            <Icon size={18} />{label}
          </NavLink>
        ))}
      </nav>
    </>
  );
}
