import { Bell, Building2, LogOut } from 'lucide-react';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { listDueReminders, type TaskResponse } from '../../shared/api/tasks';

export function Topbar() {
  const { currentOrganization, currentUser, logout } = useTenantAuth();
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [reminders, setReminders] = useState<TaskResponse[]>([]);
  const [loadingReminders, setLoadingReminders] = useState(false);

  const toggleNotifications = () => {
    if (notificationsOpen) {
      setNotificationsOpen(false);
      return;
    }
    setNotificationsOpen(true);
    setLoadingReminders(true);
    listDueReminders()
      .then(setReminders)
      .catch(() => setReminders([]))
      .finally(() => setLoadingReminders(false));
  };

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
          <div className="relative">
            <button type="button" onClick={toggleNotifications} aria-label="Notificaciones" aria-expanded={notificationsOpen} className="relative flex h-9 w-9 items-center justify-center rounded-lg border border-slate-200 text-slate-500 hover:bg-slate-50">
              <Bell size={17} />
              {reminders.length > 0 && <span className="absolute -right-1 -top-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-cyan-500 px-1 text-[9px] font-bold text-white ring-2 ring-white">{reminders.length}</span>}
            </button>
            {notificationsOpen && (
              <div className="absolute right-0 z-30 mt-2 w-72 rounded-xl border border-slate-200 bg-white p-3 shadow-lg">
                <p className="text-xs font-bold text-slate-800">Recordatorios vencidos</p>
                {loadingReminders && <p className="mt-3 text-xs text-slate-400">Cargando...</p>}
                {!loadingReminders && reminders.length === 0 && <p className="mt-3 text-xs text-slate-400">Sin recordatorios pendientes.</p>}
                {!loadingReminders && reminders.length > 0 && (
                  <ul className="mt-3 space-y-2">
                    {reminders.map((task) => <li key={task.id} className="rounded-lg bg-slate-50 px-3 py-2 text-xs text-slate-700">{task.title}</li>)}
                  </ul>
                )}
                <Link to="/tasks" onClick={() => setNotificationsOpen(false)} className="mt-3 block text-center text-xs font-semibold text-blue-600 hover:text-blue-700">Ver tareas</Link>
              </div>
            )}
          </div>
          <div className="flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-2.5 py-2">
            <div className="hidden text-right sm:block">
              <p className="text-xs font-semibold text-slate-700">{currentUser.fullName}</p>
              <p className="text-[10px] text-slate-400">{currentUser.role === 'admin' ? 'Administrador' : 'Agente'}</p>
            </div>
            <button type="button" onClick={logout} aria-label="Cerrar sesión" className="flex h-9 w-9 items-center justify-center rounded-lg border border-slate-200 bg-white text-slate-500 hover:bg-slate-100" title="Cerrar sesión">
              <LogOut size={15} />
            </button>
          </div>
        </div>
      </div>
    </header>
  );
}
