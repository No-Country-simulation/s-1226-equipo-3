import { Bell, Building2, ChevronDown, FlaskConical, Search } from 'lucide-react';
import { demoTenants } from '../../app/demoData';
import { useTenantAuth } from '../../app/TenantAuthProvider';

export function Topbar() {
  const { currentOrganization, currentUser, switchOrganization, switchRole } = useTenantAuth();

  return (
    <header className="sticky top-0 z-20 border-b border-slate-200/80 bg-white/90 backdrop-blur-xl">
      <div className="flex min-h-[76px] flex-wrap items-center justify-between gap-3 px-5 py-3 sm:px-8 lg:px-10">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-50 text-blue-600 lg:hidden">
            <Building2 size={18} />
          </div>
          <div>
            <p className="text-[10px] font-semibold uppercase tracking-[0.13em] text-slate-400">Empresa activa</p>
            <p className="text-sm font-bold text-slate-800">{currentOrganization.name}</p>
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-2 sm:gap-3">
          <div className="hidden h-9 items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 text-xs text-slate-400 md:flex">
            <Search size={15} /> Buscar en el CRM <kbd className="ml-8 rounded border border-slate-200 bg-white px-1.5 py-0.5 text-[10px]">⌘ K</kbd>
          </div>
          <button type="button" aria-label="Notificaciones" className="relative flex h-9 w-9 items-center justify-center rounded-lg border border-slate-200 text-slate-500 hover:bg-slate-50">
            <Bell size={17} />
            <span className="absolute right-2 top-2 h-1.5 w-1.5 rounded-full bg-cyan-500 ring-2 ring-white" />
          </button>
          <div className="flex flex-wrap items-center gap-2 rounded-xl border border-cyan-100 bg-cyan-50/70 px-2.5 py-2">
            <span className="flex items-center gap-1.5 text-[10px] font-bold uppercase tracking-wide text-cyan-800">
              <FlaskConical size={13} /> Desarrollo
            </span>
            <label className="relative">
              <span className="sr-only">Cambiar empresa</span>
              <select
                aria-label="Cambiar Empresa"
                value={currentOrganization.id}
                onChange={(event) => switchOrganization(event.target.value)}
                className="max-w-32 appearance-none rounded-md border border-cyan-100 bg-white py-1.5 pl-2.5 pr-7 text-xs font-semibold text-slate-700 outline-none focus:border-cyan-500 focus:ring-2 focus:ring-cyan-100"
              >
                {demoTenants.map(({ organization }) => (
                  <option key={organization.id} value={organization.id}>{organization.name}</option>
                ))}
              </select>
              <ChevronDown size={13} className="pointer-events-none absolute right-2 top-2 text-slate-400" />
            </label>
            <label className="relative">
              <span className="sr-only">Cambiar rol</span>
              <select
                aria-label="Cambiar Rol"
                value={currentUser.role}
                onChange={(event) => switchRole(event.target.value as 'admin' | 'agent')}
                className="max-w-40 appearance-none rounded-md border border-cyan-100 bg-white py-1.5 pl-2.5 pr-7 text-xs font-semibold text-slate-700 outline-none focus:border-cyan-500 focus:ring-2 focus:ring-cyan-100"
              >
                <option value="admin">Administrador</option>
                <option value="agent">Agente comercial</option>
              </select>
              <ChevronDown size={13} className="pointer-events-none absolute right-2 top-2 text-slate-400" />
            </label>
          </div>
        </div>
      </div>
    </header>
  );
}
