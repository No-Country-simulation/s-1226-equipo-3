import { CalendarDays, Check, Circle, Plus } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import { completeTask, createTask, listTasks, type TaskResponse } from '../../shared/api/tasks';

export function TasksPage() {
  const { currentUser } = useTenantAuth();
  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [error, setError] = useState('');
  const [newTitle, setNewTitle] = useState('');
  const [creating, setCreating] = useState(false);

  const reload = () => listTasks().then((result) => setTasks(result.content)).catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar tareas'));

  useEffect(() => { reload(); }, []);

  const toggle = async (task: TaskResponse) => {
    if (task.status === 'COMPLETED') return;
    try { await completeTask(task.id); await reload(); } catch (exception) { setError(exception instanceof Error ? exception.message : 'No se pudo completar la tarea'); }
  };

  const add = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!newTitle.trim()) return;
    setCreating(true);
    try {
      await createTask({ title: newTitle.trim(), assignedToUserId: Number(currentUser.id) });
      setNewTitle('');
      await reload();
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo crear la tarea');
    } finally {
      setCreating(false);
    }
  };

  const openTasks = tasks.filter((task) => task.status !== 'COMPLETED');
  const doneTasks = tasks.filter((task) => task.status === 'COMPLETED');

  return (
    <>
      <PageHeader eyebrow="Seguimiento comercial" title="Tareas y seguimientos" description="Mantén el ritmo de cada oportunidad con próximos pasos claros." />
      <form onSubmit={add} className="mb-5 flex gap-2"><input aria-label="Título de nueva tarea" value={newTitle} onChange={(event) => setNewTitle(event.target.value)} placeholder="Título de la nueva tarea" className="min-w-0 flex-1 rounded-lg border border-slate-200 px-3 py-2.5 text-sm outline-none" /><button type="submit" disabled={creating || !newTitle.trim()} className="primary-button"><Plus size={16} /> {creating ? 'Creando...' : 'Nueva tarea'}</button></form>
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
      <div className="grid gap-5 lg:grid-cols-[1fr_300px]">
        <section className="rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70"><div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><div><h2 className="text-sm font-bold">Próximas tareas</h2><p className="mt-1 text-xs text-slate-400">{openTasks.length} seguimientos pendientes</p></div><CalendarDays size={18} className="text-slate-400" /></div>
          <div className="divide-y divide-slate-100">{tasks.map((task) => { const completed = task.status === 'COMPLETED'; return <div key={task.id} className="flex items-center gap-4 px-5 py-4"><button type="button" onClick={() => toggle(task)} aria-label={completed ? 'Tarea completada' : 'Completar tarea'} className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border ${completed ? 'border-emerald-500 bg-emerald-500 text-white' : 'border-slate-300 text-transparent hover:border-blue-500'}`}>{completed ? <Check size={12} /> : <Circle size={9} />}</button><div className="min-w-0 flex-1"><p className={`truncate text-sm font-semibold ${completed ? 'text-slate-400 line-through' : 'text-slate-800'}`}>{task.title}</p><p className="mt-1 text-xs text-slate-400">{task.description || 'Sin descripción'}</p></div><span className="whitespace-nowrap rounded-lg px-2.5 py-1.5 text-[10px] font-semibold text-slate-500">{task.dueAt ? new Date(task.dueAt).toLocaleDateString('es') : 'Sin fecha'}</span></div>; })}
          {tasks.length === 0 && <p className="px-5 py-10 text-center text-sm text-slate-400">No hay tareas.</p>}</div>
        </section>
        <aside className="space-y-5"><div className="rounded-2xl border border-blue-100 bg-gradient-to-br from-blue-600 to-cyan-600 p-5 text-white"><p className="text-xs text-blue-100">Esta semana</p><p className="mt-2 text-3xl font-bold">{openTasks.length}</p><p className="mt-1 text-xs text-blue-100">tareas pendientes</p><p className="mt-5 text-[10px] text-blue-100">{doneTasks.length} completadas</p></div></aside>
      </div>
    </>
  );
}
