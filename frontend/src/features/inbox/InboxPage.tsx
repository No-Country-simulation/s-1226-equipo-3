import {
  ArrowUpRight,
  Circle,
  Mail,
  MessageCircle,
  Phone,
  Plus,
  RefreshCw,
  Search,
  User,
  CheckCircle2,
} from 'lucide-react';
import { useEffect, useMemo, useState, useCallback } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import {
  listConversations,
  updateConversation,
  listMessages,
  sendMessage,
  type Conversation,
  type Message,
} from '../../shared/api/conversations';
import {
  getContact,
  updateContact,
  removeContactTag,
  type ContactResponse,
} from '../../shared/api/contacts';
import { listTasks, createTask, completeTask, type TaskResponse } from '../../shared/api/tasks';
import { listUserDirectory, type UserDirectoryResponse } from '../../shared/api/users';

const CHANNEL_LABELS: Record<string, string> = { WHATSAPP: 'WhatsApp', EMAIL: 'Correo' };
const CHANNEL_ICONS: Record<string, React.ElementType> = { WHATSAPP: MessageCircle, EMAIL: Mail };

export function InboxPage() {
  const { currentUser } = useTenantAuth();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [activeId, setActiveId] = useState<number | null>(null);
  const [thread, setThread] = useState<Message[]>([]);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [contact, setContact] = useState<ContactResponse | null>(null);
  const [contactTasks, setContactTasks] = useState<TaskResponse[]>([]);
  const [users, setUsers] = useState<UserDirectoryResponse[]>([]);
  const [creatingTask, setCreatingTask] = useState(false);
  const [newTaskTitle, setNewTaskTitle] = useState('');
  const [confirmConvert, setConfirmConvert] = useState(false);

  const reloadConversations = useCallback(() => {
    setLoading(true);
    const params: { channel?: string; status?: string; q?: string; page?: number; size?: number } = { page: 0, size: 50 };
    const ch = searchParams.get('channel');
    const st = searchParams.get('status');
    const q = searchParams.get('q');
    if (ch) params.channel = ch;
    if (st) params.status = st;
    if (q) params.q = q;
    return listConversations(params)
      .then((result) => {
        setConversations(result.content);
        if (activeId === null && result.content[0]) setActiveId(result.content[0].id);
        setError('');
      })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar conversaciones'))
      .finally(() => setLoading(false));
  }, [searchParams, activeId]);

  useEffect(() => { reloadConversations(); }, [reloadConversations]);

  useEffect(() => {
    if (activeId === null) return;
    listMessages(activeId)
      .then((result) => setThread([...result.content].reverse()))
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar mensajes'));
  }, [activeId]);

  const selected = useMemo(() => conversations.find((item) => item.id === activeId) || null, [conversations, activeId]);

  useEffect(() => {
    if (!selected) { setContact(null); setContactTasks([]); return; }
    getContact(selected.contactId)
      .then((c) => { setContact(c); })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudo cargar el contacto'));
    listTasks({ contactId: selected.contactId, page: 0, size: 20 })
      .then((result) => setContactTasks(result.content))
      .catch(() => setContactTasks([]));
  }, [selected]);

  useEffect(() => {
    listUserDirectory().then((u) => setUsers(u)).catch(() => setUsers([]));
  }, []);

  const convertToCustomer = async () => {
    if (!contact) return;
    try {
      const updated = await updateContact(contact.id, { type: 'CUSTOMER' as const });
      setContact(updated);
      setConfirmConvert(false);
      setError('');
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo convertir el contacto');
    }
  };

  const removeTag = async (tagId: number) => {
    if (!contact) return;
    try {
      await removeContactTag(contact.id, tagId);
      const updated = await getContact(contact.id);
      setContact(updated);
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo quitar la etiqueta');
    }
  };

  const createTaskForContact = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!contact || !newTaskTitle.trim()) return;
    setCreatingTask(true);
    try {
      await createTask({
        title: newTaskTitle.trim(),
        contactId: contact.id,
        assignedToUserId: Number(currentUser.id),
        origin: 'MANUAL',
      });
      setNewTaskTitle('');
      const result = await listTasks({ contactId: contact.id, page: 0, size: 20 });
      setContactTasks(result.content);
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo crear el recordatorio');
    } finally {
      setCreatingTask(false);
    }
  };

  const completeContactTask = async (task: TaskResponse) => {
    try {
      await completeTask(task.id);
      const result = await listTasks({ contactId: contact!.id, page: 0, size: 20 });
      setContactTasks(result.content);
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo completar el recordatorio');
    }
  };

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (activeId === null || !draft.trim()) return;
    try {
      const message = await sendMessage(activeId, draft.trim());
      setThread((current) => [...current, message]);
      setDraft('');
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo enviar el mensaje');
    }
  };

  const formatTime = (iso: string | null) => {
    if (!iso) return '';
    return new Date(iso).toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit' });
  };

  const initials = (name: string) => name.split(' ').map((p) => p[0]).slice(0, 2).join('');

  if (!selected) {
    return (
      <>
        <PageHeader eyebrow="Conversaciones" title="Bandeja omnicanal" description="Sigue cada conversación de WhatsApp y correo desde un solo lugar." />
        {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
        <div className="flex flex-1 items-center justify-center text-sm text-slate-400">Selecciona una conversación.</div>
      </>
    );
  }

  return (
    <>
      <PageHeader
        eyebrow="Conversaciones"
        title={selected.contactName}
        description={`${CHANNEL_LABELS[selected.channel]} · ${selected.status === 'OPEN' ? 'Abierta' : 'Cerrada'}`}
        action={
          <div className="flex items-center gap-2">
            <button type="button" onClick={reloadConversations} className="text-slate-400 hover:text-slate-600" title="Recargar">
              <RefreshCw size={17} />
            </button>
          </div>
        }
      />
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}

      <section className="grid min-h-[560px] overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70 xl:grid-cols-[320px_minmax(0,1fr)_300px]">
        {/* Columna 1: Lista de conversaciones */}
        <div className="border-b xl:border-b-0 xl:border-r border-slate-100 flex flex-col max-h-[320px] xl:max-h-none">
          <div className="flex items-center justify-between border-b border-slate-100 px-4 py-3">
            <h2 className="text-sm font-bold">Conversaciones <span className="ml-1 rounded-full bg-blue-50 px-2 py-0.5 text-[11px] text-blue-700">{conversations.length}</span></h2>
            <button type="button" onClick={reloadConversations} className="text-slate-400 hover:text-slate-600" title="Recargar"><RefreshCw size={17} /></button>
          </div>
          <div className="px-3 py-2">
            <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-slate-400">
              <Search size={15} />
              <input
                aria-label="Buscar conversación"
                value={searchParams.get('q') || ''}
                onChange={(e) => {
                  const p = new URLSearchParams(searchParams);
                  if (e.target.value) p.set('q', e.target.value); else p.delete('q');
                  setSearchParams(p);
                }}
                placeholder="Buscar contacto..."
                className="w-full bg-transparent text-xs text-slate-700 outline-none"
              />
            </div>
          </div>
          <div className="flex-1 overflow-y-auto">
            {loading && <p className="px-4 py-8 text-center text-xs text-slate-400">Cargando...</p>}
            {conversations.map((conversation) => {
              const Icon = CHANNEL_ICONS[conversation.channel] || Circle;
              return (
                <button
                  key={conversation.id}
                  onClick={() => setActiveId(conversation.id)}
                  className={`flex w-full gap-3 border-l-2 px-4 py-3 text-left transition-colors ${activeId === conversation.id ? 'border-blue-600 bg-blue-50/60' : 'border-transparent hover:bg-slate-50'}`}
                >
                  <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-100 to-cyan-100 text-xs font-bold text-blue-800">
                    {initials(conversation.contactName)}
                  </span>
                  <span className="min-w-0 flex-1">
                    <span className="block truncate text-sm font-semibold text-slate-800">{conversation.contactName}</span>
                    <span className="mt-1 flex items-center gap-1 text-[10px] font-medium text-slate-400">
                      <Icon size={12} /> {CHANNEL_LABELS[conversation.channel]}
                    </span>
                  </span>
                </button>
              );
            })}
            {!loading && conversations.length === 0 && <p className="px-4 py-8 text-center text-xs text-slate-400">No hay conversaciones.</p>}
          </div>
        </div>

        {/* Columna 2: Chat */}
        <div className="border-b xl:border-b-0 xl:border-r border-slate-100 flex flex-col min-w-0 min-h-[420px]">
          <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between border-b border-slate-100 px-4 sm:px-5 py-4">
            <div className="flex items-center gap-3 min-w-0">
              <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-cyan-100 text-xs font-bold text-cyan-800">{initials(selected.contactName)}</span>
              <div className="min-w-0">
                <p className="text-sm font-bold truncate">{selected.contactName}</p>
                <p className="mt-0.5 text-xs text-slate-500 truncate">{selected.contactCompany || 'Sin empresa'} · {selected.contactType || 'Sin tipo'}</p>
              </div>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              <select
                value={selected.assignedToUserId ? String(selected.assignedToUserId) : ''}
                onChange={(e) => {
                  if (!selected) return;
                  updateConversation(selected.id, { assignedToUserId: e.target.value ? Number(e.target.value) : undefined })
                    .then(() => reloadConversations())
                    .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudo asignar'));
                }}
                className="rounded-lg border border-slate-200 px-2 py-1.5 text-xs outline-none focus:ring-2 focus:ring-blue-500 max-w-full"
              >
                <option value="">Sin asignar</option>
                {users.map((u) => (
                  <option key={u.id} value={String(u.id)}>{u.fullName}</option>
                ))}
              </select>
              {contact && (
                <button type="button" onClick={() => navigate(`/contacts/${contact.type === 'LEAD' ? 'leads' : 'clients'}?edit=${contact.id}`)} className="flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50">
                  Ver contacto <ArrowUpRight size={14} />
                </button>
              )}
            </div>
          </div>
          <div className="flex flex-1 flex-col justify-end gap-2 bg-slate-50/60 p-4 overflow-y-auto">
            {thread.map((message) => (
              <div key={message.id} className={`max-w-[80%] rounded-2xl px-4 py-3 text-sm leading-relaxed shadow-sm ${message.direction === 'OUTBOUND' ? 'ml-auto rounded-br-md bg-blue-600 text-white' : 'rounded-bl-md border border-slate-100 bg-white text-slate-700'}`}>
                <p>{message.body}</p>
                <p className="mt-1.5 text-[10px] opacity-70 text-right">{formatTime(message.sentAt || message.createdAt)}</p>
              </div>
            ))}
            {thread.length === 0 && <p className="text-center text-sm text-slate-400">Sin mensajes.</p>}
          </div>
          <form className="m-3 flex items-center gap-2 rounded-xl border border-slate-200 bg-white p-2" onSubmit={submit}>
            <input
              aria-label="Escribe un mensaje"
              value={draft}
              onChange={(e) => setDraft(e.target.value)}
              placeholder="Escribe un mensaje..."
              className="min-w-0 flex-1 bg-transparent px-2 text-sm outline-none"
            />
            <button type="submit" className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-600 text-white" aria-label="Enviar mensaje">
              <ArrowUpRight size={17} />
            </button>
          </form>
        </div>

        {/* Columna 3: Sidebar del contacto */}
        <div className="flex flex-col">
          <div className="border-b border-slate-100 px-4 py-3">
            <h2 className="text-xs font-bold text-slate-500 uppercase tracking-wider">Contacto</h2>
          </div>
          <div className="p-4 space-y-4">
            <div className="flex items-center gap-3">
              <span className="flex h-12 w-12 items-center justify-center rounded-full bg-blue-100 text-sm font-bold text-blue-800">{initials(contact?.firstName + ' ' + (contact?.lastName || '') || selected.contactName)}</span>
              <div className="min-w-0 flex-1">
                <p className="text-sm font-bold text-slate-800 truncate">{contact?.firstName} {contact?.lastName || ''}</p>
                <p className="text-xs text-slate-500">{contact?.company || 'Sin empresa'}</p>
                {contact?.type && <span className={`mt-1 inline-block rounded-full px-2 py-0.5 text-[10px] font-semibold ${contact.type === 'LEAD' ? 'bg-blue-50 text-blue-700 border border-blue-100' : 'bg-emerald-50 text-emerald-700 border border-emerald-100'}`}>{contact.type === 'LEAD' ? 'Lead' : 'Cliente'}</span>}
              </div>
            </div>

            {contact && contact.type === 'LEAD' && (
              <button type="button" onClick={() => setConfirmConvert(true)} className="inline-flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-600 px-3 py-2.5 text-xs font-semibold text-white shadow-sm hover:bg-emerald-700 transition-colors">
                <CheckCircle2 size={15} />
                <span>Convertir lead a cliente</span>
              </button>
            )}

            <div className="space-y-2">
              <h3 className="text-[10px] font-bold text-slate-500 uppercase tracking-wider">Datos del contacto</h3>
              {contact?.phone && (
                <div className="flex items-start gap-2 text-xs text-slate-600">
                  <Phone className="mt-0.5 text-slate-400" size={14} /> <span>{contact.phone}</span>
                </div>
              )}
              {contact?.email && (
                <div className="flex items-start gap-2 text-xs text-slate-600">
                  <Mail size={14} className="mt-0.5 text-slate-400" /> <span>{contact.email}</span>
                </div>
              )}
              {contact?.company && (
                <div className="flex items-start gap-2 text-xs text-slate-600">
                  <User size={14} className="mt-0.5 text-slate-400" /> <span>{contact.company}</span>
                </div>
              )}
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <h3 className="text-[10px] font-bold text-slate-500 uppercase tracking-wider">Etiquetas</h3>
              </div>
              <div className="flex flex-wrap gap-1">
                {contact?.tags?.map((tag) => (
                  <div key={tag.id} className="flex items-center gap-1.5 rounded bg-blue-50 px-2 py-1 text-[10px] font-medium text-blue-700 border border-blue-100">
                    <span>{tag.name}</span>
                    <button type="button" onClick={() => removeTag(tag.id)} className="rounded hover:bg-blue-100 text-blue-500" title="Quitar etiqueta">×</button>
                  </div>
                ))}
                {contact?.tags?.length === 0 && <span className="text-[10px] text-slate-400">Sin etiquetas</span>}
              </div>
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <h3 className="text-[10px] font-bold text-slate-500 uppercase tracking-wider">Próximos recordatorios</h3>
              </div>
              {contactTasks.length === 0 ? (
                <p className="text-[11px] text-slate-400 text-center py-3">Sin tareas vinculadas.</p>
              ) : (
                <div className="space-y-1">
                  {contactTasks.map((task) => (
                    <div key={task.id} className="flex items-start gap-2 p-2 rounded border border-slate-100 text-xs">
                      <div className="flex h-4 w-4 shrink-0 items-center justify-center rounded-full border border-slate-300 text-transparent">
                        <Circle size={7} />
                      </div>
                      <div className="min-w-0 flex-1">
                        <p className="text-slate-700 leading-none">{task.title}</p>
                        <p className="mt-0.5 text-[10px] text-slate-400">{formatTime(task.dueAt || task.createdAt)}</p>
                      </div>
                      <button type="button" onClick={() => completeContactTask(task)} className="p-1 rounded hover:bg-slate-100 text-slate-400 hover:text-emerald-600" title="Completar">
                        <CheckCircle2 size={12} />
                      </button>
                    </div>
                  ))}
                </div>
              )}
              <form onSubmit={createTaskForContact} className="mt-3 flex items-center gap-2">
                <input
                  value={newTaskTitle}
                  onChange={(e) => setNewTaskTitle(e.target.value)}
                  placeholder="Nuevo recordatorio para este contacto"
                  className="flex-1 rounded-lg border border-slate-200 px-2 py-1.5 text-[11px] outline-none focus:ring-2 focus:ring-blue-500"
                />
                <button type="submit" disabled={creatingTask || !newTaskTitle.trim()} className="flex h-8 w-8 items-center justify-center rounded-lg bg-blue-600 text-white" aria-label="Crear recordatorio">
                  <Plus size={14} />
                </button>
              </form>
            </div>
          </div>
        </div>
      </section>

      {confirmConvert && contact && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 p-4" onClick={() => setConfirmConvert(false)}>
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-semibold text-slate-800">Convertir lead a cliente</h3>
            <p className="mt-2 text-sm text-slate-600">
              ¿Convertir este lead a cliente? Se conservan etiquetas, etapa e historial.
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button type="button" onClick={() => setConfirmConvert(false)} className="rounded-lg border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-50">
                Cancelar
              </button>
              <button type="button" onClick={convertToCustomer} className="inline-flex items-center gap-2 rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700">
                <CheckCircle2 size={16} />
                Confirmar
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
