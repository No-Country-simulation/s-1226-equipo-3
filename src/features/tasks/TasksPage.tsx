import { CalendarDays, Check, Circle, Plus } from 'lucide-react';
import { useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';

export function TasksPage() {
  const { tasks, contacts, currentOrganization } = useTenantAuth();
  const [completedByOrganization, setCompletedByOrganization] = useState<Record<string, string[]>>(
    () => Object.fromEntries([[currentOrganization.id, tasks.filter((task) => task.completed).map((task) => task.id)]]),
  );
  const completedIds = completedByOrganization[currentOrganization.id] ?? tasks.filter((task) => task.completed).map((task) => task.id);
  const openTasks = tasks.filter((task) => !completedIds.includes(task.id));
  const doneTasks = tasks.filter((task) => completedIds.includes(task.id));
  const toggleTask = (id: string) => setCompletedByOrganization((current) => {
    const organizationTasks = current[currentOrganization.id] ?? tasks.filter((task) => task.completed).map((task) => task.id);
    return {
      ...current,
      [currentOrganization.id]: organizationTasks.includes(id)
        ? organizationTasks.filter((item) => item !== id)
        : [...organizationTasks, id],
    };
  });

  return (
    <>
      <PageHeader eyebrow="Seguimiento comercial" title="Tareas y seguimientos" description="Mantén el ritmo de cada oportunidad con próximos pasos claros." action={<button className="primary-button"><Plus size={16} /> Nueva tarea</button>} />
      <div className="grid gap-5 lg:grid-cols-[1fr_300px]">
        <section className="rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70">
          <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><div><h2 className="text-sm font-bold">Próximas tareas</h2><p className="mt-1 text-xs text-slate-400">{openTasks.length} seguimientos pendientes</p></div><CalendarDays size={18} className="text-slate-400" /></div>
          <div className="divide-y divide-slate-100">
            {tasks.map((task) => {
              const contact = contacts.find(({ id }) => id === task.contactId);
              const completed = completedIds.includes(task.id);
              return <div key={task.id} className="flex items-center gap-4 px-5 py-4">
                <button onClick={() => toggleTask(task.id)} aria-label={completed ? 'Marcar como pendiente' : 'Completar tarea'} className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border ${completed ? 'border-emerald-500 bg-emerald-500 text-white' : 'border-slate-300 text-transparent hover:border-blue-500'}`}>{completed ? <Check size={12} /> : <Circle size={9} />}</button>
                <div className="min-w-0 flex-1"><p className={`truncate text-sm font-semibold ${completed ? 'text-slate-400 line-through' : 'text-slate-800'}`}>{task.title}</p><p className="mt-1 text-xs text-slate-400">{contact?.fullName ?? 'Contacto'}</p></div>
                <span className={`whitespace-nowrap rounded-lg px-2.5 py-1.5 text-[10px] font-semibold ${completed ? 'bg-slate-50 text-slate-400' : 'bg-amber-50 text-amber-700'}`}>{completed ? 'Completada' : new Date(task.dueDate).toLocaleDateString('es', { day: 'numeric', month: 'short' })}</span>
              </div>;
            })}
          </div>
        </section>
        <aside className="space-y-5">
          <div className="rounded-2xl border border-blue-100 bg-gradient-to-br from-blue-600 to-cyan-600 p-5 text-white shadow-sm">
            <p className="text-xs font-medium text-blue-100">Esta semana</p><p className="mt-2 text-3xl font-bold">{openTasks.length}</p><p className="mt-1 text-xs text-blue-100">tareas pendientes</p>
            <div className="mt-5 h-1.5 overflow-hidden rounded-full bg-white/20"><div className="h-full w-2/3 rounded-full bg-white" /></div><p className="mt-2 text-[10px] text-blue-100">{doneTasks.length} completadas</p>
          </div>
          <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm shadow-slate-100/70"><h3 className="text-sm font-bold">Consejo de seguimiento</h3><p className="mt-2 text-xs leading-relaxed text-slate-500">Prioriza las conversaciones activas y deja siempre un próximo paso asignado para cada oportunidad.</p></div>
        </aside>
      </div>
    </>
  );
}
