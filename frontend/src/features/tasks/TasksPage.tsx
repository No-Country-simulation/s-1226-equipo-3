import {
  CalendarDays,
  Check,
  Circle,
  Edit2,
  Mail,
  MessageCircle,
  Plus,
  Trash2,
  User,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import { useEffect, useState, useCallback } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import {
  createTask,
  deleteTask,
  listTasks,
  taskSummary,
  type TaskResponse,
  type TaskCreateRequest,
  type TaskUpdateRequest,
} from '../../shared/api/tasks';
import { updateTask, completeTask } from '../../shared/api/tasks';
import { listUserDirectory } from '../../shared/api/users';
import { listContacts } from '../../shared/api/contacts';

const CHANNEL_ICONS: Record<string, React.ElementType> = {
  WHATSAPP: MessageCircle,
  EMAIL: Mail,
};

const TYPE_LABELS: Record<string, string> = {
  LEAD: 'Lead',
  CUSTOMER: 'Cliente',
};

export function TasksPage() {
  const { currentUser } = useTenantAuth();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [summary, setSummary] = useState<{ overdue: number; today: number; upcoming: number; completed: number }>({ overdue: 0, today: 0, upcoming: 0, completed: 0 });
  const [contacts, setContacts] = useState<{ id: number; fullName: string; company: string | null }[]>([]);
  const [users, setUsers] = useState<{ id: number; fullName: string }[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editMode, setEditMode] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState<number | null>(null);
  const [creating, setCreating] = useState(false);

  const [form, setForm] = useState<{
    title: string;
    description: string;
    contactId: number | undefined;
    assignedToUserId: number;
    dueAt: string;
    reminderAt: string;
    suggestedChannel: string;
    origin: 'MANUAL' | 'AUTO';
    ruleKey: string;
  }>({
    title: '',
    description: '',
    contactId: undefined,
    assignedToUserId: Number(currentUser.id),
    dueAt: '',
    reminderAt: '',
    suggestedChannel: '',
    origin: 'MANUAL',
    ruleKey: '',
  });

  const reload = useCallback(() => {
    const filters = {
      page: 0,
      size: 50,
      status: searchParams.get('status') || undefined,
      assignedTo: searchParams.get('assignedTo') ? Number(searchParams.get('assignedTo')) : undefined,
      origin: searchParams.get('origin') || undefined,
      overdue: searchParams.get('overdue') === 'true' ? true : undefined,
      dueFrom: searchParams.get('dueFrom') || undefined,
      dueTo: searchParams.get('dueTo') || undefined,
      q: searchParams.get('q') || undefined,
    };
    setLoading(true);
    Promise.all([listTasks(filters), taskSummary(), listContacts({ page: 0, size: 100 }), listUserDirectory()])
      .then(([tasksResult, summaryResult, contactsResult, usersResult]) => {
        setTasks(tasksResult.content);
        setSummary(summaryResult);
        setContacts(contactsResult.content.map((c) => ({ id: c.id, fullName: c.fullName, company: c.company })));
        setUsers(usersResult.map((u) => ({ id: u.id, fullName: u.fullName })));
        setError('');
      })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar las tareas'))
      .finally(() => setLoading(false));
  }, [searchParams]);

  useEffect(() => { reload(); }, [reload]);

  const openModal = (task?: TaskResponse) => {
    if (task) {
      setEditMode(true);
      setEditingId(task.id);
      setForm({
        title: task.title,
        description: task.description || '',
        contactId: task.contactId ?? undefined,
        assignedToUserId: task.assignedToUserId,
        dueAt: task.dueAt ? task.dueAt.slice(0, 16) : '',
        reminderAt: task.reminderAt ? task.reminderAt.slice(0, 16) : '',
        suggestedChannel: task.suggestedChannel || '',
        origin: task.origin,
        ruleKey: task.ruleKey || '',
      });
    } else {
      setEditMode(false);
      setEditingId(null);
      setForm({
        title: '',
        description: '',
        contactId: undefined,
        assignedToUserId: Number(currentUser.id),
        dueAt: '',
        reminderAt: '',
        suggestedChannel: '',
        origin: 'MANUAL',
        ruleKey: '',
      });
    }
    setModalOpen(true);
  };

  const closeModal = () => { setModalOpen(false); setEditingId(null); };

  const save = async (event: React.FormEvent) => {
    event.preventDefault();
    setCreating(true);
    try {
      const request: TaskCreateRequest | TaskUpdateRequest = {
        title: form.title.trim(),
        description: form.description || undefined,
        contactId: form.contactId,
        assignedToUserId: form.assignedToUserId,
        dueAt: form.dueAt ? new Date(form.dueAt).toISOString() : undefined,
        reminderAt: form.reminderAt ? new Date(form.reminderAt).toISOString() : undefined,
        suggestedChannel: form.suggestedChannel || undefined,
        origin: form.origin,
        ruleKey: form.ruleKey || undefined,
      };
      if (editMode && editingId != null) {
        await updateTask(editingId, request as TaskUpdateRequest);
      } else {
        await createTask(request as TaskCreateRequest);
      }
      closeModal();
      await reload();
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo guardar el recordatorio');
    } finally {
      setCreating(false);
    }
  };

  const toggleComplete = async (task: TaskResponse) => {
    try {
      await completeTask(task.id);
      await reload();
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo actualizar la tarea');
    }
  };

  const handleDelete = async (id: number) => {
    try {
      await deleteTask(id);
      setConfirmDeleteId(null);
      await reload();
    } catch (e) { setError(e instanceof Error ? e.message : 'No se pudo eliminar'); }
  };

  const openContact = (contactId: number | null) => {
    if (!contactId) return;
    navigate(`/contacts/${contactId}`);
  };

  const overdueCount = summary.overdue;

  const channelIcon = (channel: string | null) => {
    const Icon = CHANNEL_ICONS[channel || ''] || Circle;
    return <Icon size={14} />;
  };

  const typeBadge = (type: string | null) => {
    if (!type) return <span className="text-xs text-slate-400">—</span>;
    const label = TYPE_LABELS[type] || type;
    const isLead = type === 'LEAD';
    return (
      <span className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${isLead ? 'bg-blue-50 text-blue-700 border border-blue-100' : 'bg-emerald-50 text-emerald-700 border border-emerald-100'}`}>
        {label}
      </span>
    );
  };

  const formatDue = (dueAt: string | null) => {
    if (!dueAt) return 'Sin fecha';
    const d = new Date(dueAt);
    return d.toLocaleDateString('es-CO', { day: '2-digit', month: 'short' }) + ' - ' + d.toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit' });
  };

  const setFilter = (key: string, value: string | null) => {
    const params = new URLSearchParams(searchParams);
    if (value) params.set(key, value); else params.delete(key);
    setSearchParams(params);
  };

  return (
    <>
      <PageHeader
        eyebrow="Seguimiento comercial"
        title="Recordatorios y tareas"
        description="Organiza los próximos pasos de cada oportunidad con fechas, responsables y canales."
        action={<button type="button" onClick={() => openModal()} className="primary-button"><Plus size={16} /> Crear recordatorio</button>}
      />
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}

      {/* Filtros */}
      <div className="mb-4 flex flex-wrap gap-3 items-center">
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <User size={14} className="text-slate-400" />
          <select
            value={searchParams.get('assignedTo') || ''}
            onChange={(e) => setFilter('assignedTo', e.target.value || null)}
            className="bg-transparent border-none text-sm text-slate-700 outline-none min-w-[120px]"
          >
            <option value="">Todos los agentes</option>
            {users.map((u) => (
              <option key={u.id} value={String(u.id)}>{u.fullName}</option>
            ))}
          </select>
        </div>
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <CalendarDays size={14} className="text-slate-400" />
          <select
            value={searchParams.get('status') || ''}
            onChange={(e) => setFilter('status', e.target.value || null)}
            className="bg-transparent border-none text-sm text-slate-700 outline-none"
          >
            <option value="">Estado: Todos</option>
            <option value="PENDING">Pendientes</option>
            <option value="COMPLETED">Completadas</option>
            <option value="CANCELLED">Canceladas</option>
          </select>
        </div>
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <AlertCircle size={14} className="text-slate-400" />
          <select
            value={searchParams.get('origin') || ''}
            onChange={(e) => setFilter('origin', e.target.value || null)}
            className="bg-transparent border-none text-sm text-slate-700 outline-none"
          >
            <option value="">Origen: Todos</option>
            <option value="MANUAL">Manual</option>
            <option value="AUTO">Automático</option>
          </select>
        </div>
        <button type="button" onClick={() => setFilter('overdue', searchParams.get('overdue') === 'true' ? null : 'true')} className={`flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-semibold transition-colors ${searchParams.get('overdue') === 'true' ? 'bg-amber-50 text-amber-700 border border-amber-200' : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-50'}`}>
          <AlertCircle size={14} className={searchParams.get('overdue') === 'true' ? 'text-amber-600' : 'text-slate-400'} />
          ATRASADOS {overdueCount}
        </button>
        <button type="button" onClick={() => { setFilter('q', null); setFilter('status', null); setFilter('assignedTo', null); setFilter('origin', null); setFilter('overdue', null); }} className="text-xs text-slate-500 hover:text-slate-700 underline underline-offset-4">Limpiar filtros</button>
      </div>

      {/* Lista de tareas */}
      <div className="divide-y divide-slate-100">
        {loading && <p className="px-4 py-8 text-center text-xs text-slate-400">Cargando recordatorios...</p>}
        {tasks.length === 0 && !loading && <p className="px-4 py-12 text-center text-sm text-slate-400">No hay recordatorios que coincidan con los filtros.</p>}
        {tasks.map((task) => (
          <div key={task.id} className="px-4 py-4 hover:bg-slate-50 transition-colors">
            <div className="flex flex-col gap-3 sm:flex-row sm:items-start">
              <div className="flex items-start gap-3 min-w-0 flex-1">
                <button type="button" onClick={() => toggleComplete(task)} aria-label={task.status === 'COMPLETED' ? 'Marcar como pendiente' : 'Completar tarea'} className={`mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full border ${task.status === 'COMPLETED' ? 'border-emerald-500 bg-emerald-500 text-white' : 'border-slate-300 text-transparent hover:border-blue-500'}`}>
                  {task.status === 'COMPLETED' ? <Check size={12} /> : <Circle size={9} />}
                </button>
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2 mb-1">
                    <p className={`text-sm font-semibold break-words ${task.status === 'COMPLETED' ? 'text-slate-400 line-through' : 'text-slate-800'}`} title={task.title}>
                      {task.title}
                    </p>
                    {task.origin === 'AUTO' && (
                      <span className="rounded bg-amber-100 px-2 py-0.5 text-[10px] font-semibold text-amber-700">Auto: {task.ruleKey || ''}</span>
                    )}
                  </div>
                  <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-slate-500">
                    {task.contactName && (
                      <span className="truncate max-w-[220px]" title={`${task.contactName}${task.contactCompany ? ' - ' + task.contactCompany : ''}`}>
                        {task.contactName}{task.contactCompany ? ' - ' + task.contactCompany : ''}
                      </span>
                    )}
                    {task.contactType && <span>{typeBadge(task.contactType)}</span>}
                    <span className="hidden sm:inline">·</span>
                    <span>{formatDue(task.dueAt)}</span>
                  </div>
                  <div className="flex flex-wrap items-center gap-x-4 gap-y-1 mt-1.5">
                    <span className="flex items-center gap-1 text-xs text-slate-400">
                      {channelIcon(task.suggestedChannel)} {task.suggestedChannel || '—'}
                    </span>
                    <span className="flex items-center gap-1 text-xs text-slate-400">
                      <User size={12} /> {task.assignedToName || 'Sin asignar'}
                    </span>
                  </div>
                </div>
              </div>
              <div className="flex items-center gap-1 self-end sm:self-auto sm:ml-2">
                <button type="button" onClick={() => openContact(task.contactId)} className="p-2 rounded hover:bg-slate-100 text-slate-400 hover:text-blue-600" title="Abrir contacto">
                  <User size={14} />
                </button>
                <button type="button" onClick={() => openModal(task)} className="p-2 rounded hover:bg-slate-100 text-slate-400 hover:text-blue-600" title="Editar">
                  <Edit2 size={14} />
                </button>
                <button type="button" onClick={() => toggleComplete(task)} className="p-2 rounded hover:bg-slate-100 text-slate-400 hover:text-emerald-600" title={task.status === 'COMPLETED' ? 'Reabrir' : 'Completar'}>
                  {task.status === 'COMPLETED' ? <CheckCircle2 size={14} /> : <AlertCircle size={14} />}
                </button>
                <button type="button" onClick={() => setConfirmDeleteId(task.id)} className="p-2 rounded hover:bg-red-50 text-slate-400 hover:text-red-600" title="Eliminar">
                  <Trash2 size={14} />
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Modal Crear/Editar recordatorio */}
      {modalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center" onClick={closeModal}>
          <div className="absolute inset-0 bg-black/40 backdrop-blur-sm" onClick={(e) => e.stopPropagation()} />
          <div className="relative z-10 w-full max-w-md bg-white rounded-xl border border-slate-200 shadow-lg mx-4" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
              <h2 className="text-sm font-bold text-slate-800">{editMode ? 'Editar recordatorio' : 'Crear recordatorio'}</h2>
              <button type="button" onClick={closeModal} className="rounded hover:bg-slate-100 text-slate-400 hover:text-slate-600">
                <span className="text-slate-400 text-lg font-bold leading-none">×</span>
              </button>
            </div>
            <form onSubmit={save} className="p-5 space-y-4">
              <div>
                <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Título <span className="text-red-500">*</span></label>
                <input
                  required
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                  placeholder="Ej. Confirmar propuesta anual"
                  className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Contacto vinculado <span className="text-red-500">*</span></label>
                <select
                  required
                  value={form.contactId ? String(form.contactId) : ''}
                  onChange={(e) => setForm({ ...form, contactId: e.target.value ? Number(e.target.value) : undefined })}
                  className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">Seleccionar contacto</option>
                  {contacts.map((c) => (
                    <option key={c.id} value={String(c.id)}>{c.fullName} - {c.company || 'Sin empresa'}</option>
                  ))}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Fecha</label>
                  <input
                    type="datetime-local"
                    value={form.dueAt}
                    onChange={(e) => setForm({ ...form, dueAt: e.target.value })}
                    className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Hora</label>
                  <input
                    type="datetime-local"
                    value={form.reminderAt}
                    onChange={(e) => setForm({ ...form, reminderAt: e.target.value })}
                    className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Canal sugerido</label>
                  <select
                    value={form.suggestedChannel}
                    onChange={(e) => setForm({ ...form, suggestedChannel: e.target.value || '' })}
                    className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">Sin especificar</option>
                    <option value="WHATSAPP">WhatsApp</option>
                    <option value="EMAIL">Correo</option>
                  </select>
                </div>
                <div>
                  <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Responsable</label>
                  <select
                    value={String(form.assignedToUserId)}
                    onChange={(e) => setForm({ ...form, assignedToUserId: Number(e.target.value) })}
                    className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    {users.map((u) => (
                      <option key={u.id} value={String(u.id)}>{u.fullName}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-[11px] font-medium text-slate-500 uppercase tracking-wider mb-1">Descripción (opcional)</label>
                <textarea
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  placeholder="Contexto para el seguimiento..."
                  rows={3}
                  className="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div className="flex justify-end gap-2">
                <button type="button" onClick={closeModal} className="rounded-lg border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-50">Cancelar</button>
                <button type="submit" disabled={creating} className="primary-button">
                  {creating ? 'Guardando...' : editMode ? 'Actualizar' : 'Guardar'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {confirmDeleteId !== null && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 p-4" onClick={() => setConfirmDeleteId(null)}>
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-semibold text-slate-800">Eliminar recordatorio</h3>
            <p className="mt-2 text-sm text-slate-600">¿Eliminar este recordatorio? Esta acción no se puede deshacer.</p>
            <div className="mt-6 flex justify-end gap-3">
              <button type="button" onClick={() => setConfirmDeleteId(null)} className="rounded-lg border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-50">
                Cancelar
              </button>
              <button type="button" onClick={() => handleDelete(confirmDeleteId)} className="inline-flex items-center gap-2 rounded-lg bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-700">
                <Trash2 size={16} />
                Eliminar
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
