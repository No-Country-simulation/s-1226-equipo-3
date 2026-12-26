import { Filter, Mail, MessageSquare, Plus, Search, SlidersHorizontal } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import type { ContactType } from '../../shared/types/crm.types';
import { PageHeader } from '../../shared/components/PageHeader';
import { createContact, deleteContact, getContact, listContacts, updateContact, type ContactCreateRequest, type ContactResponse, type ContactUpdateRequest } from '../../shared/api/contacts';
import { ApiError } from '../../shared/api/client';
import { listFunnelStages, listTags, listUsers, type FunnelStage, type TagResponse, type UserResponse } from '../../shared/api/config';
import { ContactFormModal } from './ContactFormModal';
import { createSavedView, downloadContactsCsv, listSavedViews, type SavedView } from '../../shared/api/savedViews';
import { createConversation } from '../../shared/api/conversations';

export function ContactsPage({ type }: { type: ContactType }) {
  const { currentOrganization } = useTenantAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const [query, setQuery] = useState('');
  const [stageId, setStageId] = useState<number | undefined>();
  const [tagId, setTagId] = useState<number | undefined>();
  const [assignedTo, setAssignedTo] = useState<number | undefined>();
  const [selectedView, setSelectedView] = useState('');
  const [apiContacts, setApiContacts] = useState<ContactResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [stages, setStages] = useState<FunnelStage[]>([]);
  const [tags, setTags] = useState<TagResponse[]>([]);
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<ContactResponse | null>(null);
  const [savedViews, setSavedViews] = useState<SavedView[]>([]);
  const [viewName, setViewName] = useState('');
  const [conversationTarget, setConversationTarget] = useState<{ id: number; name: string } | null>(null);
  useEffect(() => {
    setQuery('');
    setStageId(undefined);
    setSelectedView('');
    setStageId(undefined);
    setTagId(undefined);
    setAssignedTo(undefined);
    setPage(0);
  }, [currentOrganization.id, type]);
  useEffect(() => {
    const editId = Number(searchParams.get('edit'));
    Promise.all([
      listFunnelStages(), listTags(), listUsers(), listSavedViews('CONTACTS'),
      Number.isInteger(editId) && editId > 0 ? getContact(editId) : Promise.resolve(null),
    ]).then(([stageRows, tagRows, userRows, viewRows, contact]) => {
      setStages(stageRows.filter((stage) => stage.isActive));
      setTags(tagRows.content);
      setUsers(userRows.content);
      setSavedViews(viewRows);
      if (contact) {
        setEditing(contact);
        setFormOpen(true);
        setSearchParams({}, { replace: true });
      }
    }).catch(() => undefined);
  }, []);

  useEffect(() => {
    setLoading(true);
    setApiError('');
    listContacts({
      q: query || undefined,
      type: type === 'lead' ? 'LEAD' : 'CUSTOMER',
      stageId,
      tagId,
      assignedTo,
      page,
      size: 20,
      sort: 'createdAt,desc',
    }).then((response) => {
      setApiContacts(response.content);
      setTotalPages(response.totalPages);
      setTotalElements(response.totalElements);
    }).catch((exception) => {
      setApiError(exception instanceof ApiError ? exception.problem.detail : 'No se pudo cargar los contactos');
    }).finally(() => setLoading(false));
  }, [query, type, stageId, tagId, assignedTo, page]);

  const openCreate = () => {
    setEditing(null);
    setFormOpen(true);
  };

  const openEdit = async (id: string) => {
    try {
      setEditing(await getContact(Number(id)));
      setFormOpen(true);
    } catch (exception) {
      setApiError(exception instanceof ApiError ? exception.problem.detail : 'No se pudo cargar el contacto');
    }
  };

  const deleteEditingContact = async () => {
    if (!editing) return;
    await deleteContact(editing.id);
    setPage(0);
    const response = await listContacts({ q: query || undefined, type: type === 'lead' ? 'LEAD' : 'CUSTOMER', stageId, tagId, assignedTo, page: 0, size: 20, sort: 'createdAt,desc' });
    setApiContacts(response.content);
    setTotalPages(response.totalPages);
    setTotalElements(response.totalElements);
  };

  const startConversation = async (channel: 'WHATSAPP' | 'EMAIL') => {
    if (!conversationTarget) return;
    try {
      await createConversation(conversationTarget.id, channel);
      setConversationTarget(null);
      navigate('/inbox');
    } catch (exception) {
      setApiError(exception instanceof ApiError ? exception.problem.detail : 'No se pudo iniciar la conversación');
    }
  };

  const saveContact = async (request: ContactCreateRequest | ContactUpdateRequest) => {
    if (editing) {
      await updateContact(editing.id, request);
    } else {
      await createContact(request as ContactCreateRequest);
    }
    setPage(0);
    setLoading(true);
    const response = await listContacts({ q: query || undefined, type: type === 'lead' ? 'LEAD' : 'CUSTOMER', page: 0, size: 20, sort: 'createdAt,desc' });
    setApiContacts(response.content);
    setTotalPages(response.totalPages);
    setTotalElements(response.totalElements);
    setLoading(false);
  };

  const saveView = async () => {
    if (!viewName.trim()) return;
    try {
      const created = await createSavedView(viewName.trim(), 'CONTACTS', { stageId, tagId, assignedTo });
      setSavedViews((current) => [...current, created]);
      setSelectedView(String(created.id));
      setViewName('');
      setApiError('');
    } catch (exception) {
      setApiError(exception instanceof Error ? exception.message : 'No se pudo guardar la vista');
    }
  };

  const title = type === 'lead' ? 'Leads' : 'Clientes';
  const views = savedViews.filter((view) => view.module === 'CONTACTS');
  const filteredContacts = useMemo(
    () => apiContacts.map((contact) => ({
      id: String(contact.id),
      organizationId: currentOrganization.id,
      fullName: contact.fullName,
      email: contact.email || '',
      phone: contact.phone || '',
      type: contact.type === 'LEAD' ? 'lead' as const : 'client' as const,
      commercialStatus: contact.commercialStatus,
      assignedToUserId: contact.assignedToUserId ? String(contact.assignedToUserId) : null,
      assignedToName: users.find((user) => user.id === contact.assignedToUserId)?.fullName || null,
      tags: contact.tags.map((tag) => tag.name),
    })),
    [apiContacts, currentOrganization.id, users],
  );

  return (
    <>
      <PageHeader eyebrow="Contactos" title={title} description={`Gestiona ${type === 'lead' ? 'oportunidades y nuevos contactos' : 'relaciones con clientes'} de ${currentOrganization.name}.`} action={<button type="button" onClick={openCreate} className="primary-button"><Plus size={16} /> Añadir {type === 'lead' ? 'lead' : 'cliente'}</button>} />
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2">
          <label className="flex min-w-56 items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-slate-400 shadow-sm">
            <Search size={15} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar contactos..." className="w-full bg-transparent text-xs outline-none placeholder:text-slate-400" />
          </label>
          <label className="relative">
            <span className="sr-only">Filtrar por estado</span>
            <select value={stageId || ''} onChange={(event) => { setStageId(event.target.value ? Number(event.target.value) : undefined); setPage(0); }} className="appearance-none rounded-lg border border-slate-200 bg-white py-2.5 pl-9 pr-9 text-xs font-medium text-slate-600 shadow-sm outline-none focus:border-blue-400">
              <option value="">Todos los estados</option>
              {stages.map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}
            </select>
            <select aria-label="Filtrar por etiqueta" value={tagId || ''} onChange={(event) => { setTagId(event.target.value ? Number(event.target.value) : undefined); setPage(0); }} className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-medium text-slate-600 shadow-sm outline-none">
              <option value="">Todas las etiquetas</option>
              {tags.map((tag) => <option key={tag.id} value={tag.id}>{tag.name}</option>)}
            </select>
            <select aria-label="Filtrar por responsable" value={assignedTo || ''} onChange={(event) => { setAssignedTo(event.target.value ? Number(event.target.value) : undefined); setPage(0); }} className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-medium text-slate-600 shadow-sm outline-none">
              <option value="">Todos los responsables</option>
              {users.filter((user) => user.active).map((user) => <option key={user.id} value={user.id}>{user.fullName}</option>)}
            </select>
            <Filter size={14} className="pointer-events-none absolute left-3 top-2.5 text-slate-400" />
          </label>
          <button type="button" onClick={() => { setQuery(''); setStageId(undefined); setTagId(undefined); setAssignedTo(undefined); setSelectedView(''); setPage(0); }} className="flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-medium text-slate-600 shadow-sm"><SlidersHorizontal size={14} /> Limpiar filtros</button>
        </div>
        <label className="flex items-center gap-2 text-xs text-slate-500">
          <span>Vista guardada</span>
          <select aria-label="Vista guardada" value={selectedView} onChange={(event) => {
            const view = views.find((item) => String(item.id) === event.target.value);
            setSelectedView(event.target.value);
            const stageValue = view?.filters.stageId;
            const tagValue = view?.filters.tagId;
            setStageId(typeof stageValue === 'number' ? stageValue : typeof stageValue === 'string' ? Number(stageValue) : undefined);
            setTagId(typeof tagValue === 'number' ? tagValue : typeof tagValue === 'string' ? Number(tagValue) : undefined);
            const ownerValue = view?.filters.assignedTo;
            setAssignedTo(typeof ownerValue === 'number' ? ownerValue : typeof ownerValue === 'string' ? Number(ownerValue) : undefined);
          }} className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 font-medium text-slate-700 outline-none">
            <option value="">Todas las vistas</option>
            {views.map((view) => <option key={view.id} value={view.id}>{view.name}</option>)}
          </select>
          <input aria-label="Nombre de vista guardada" value={viewName} onChange={(event) => setViewName(event.target.value)} placeholder="Nombre de vista" className="w-36 rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs outline-none" />
          <button type="button" onClick={saveView} disabled={!viewName.trim()} className="rounded-lg border border-blue-200 bg-blue-50 px-3 py-2.5 text-xs font-semibold text-blue-700 disabled:opacity-40">Guardar vista</button>
        </label>
      </div>
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70">
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
          <p className="text-sm font-bold text-slate-800">{title} <span className="ml-1 font-medium text-slate-400">{filteredContacts.length}</span></p>
          <button type="button" onClick={() => downloadContactsCsv().catch((exception) => setApiError(exception instanceof Error ? exception.message : 'No se pudo exportar el CSV'))} className="text-xs font-semibold text-blue-600 hover:text-blue-700">Exportar CSV</button>
        </div>
        <div className="overflow-x-auto">
          {loading && <p role="status" aria-live="polite" className="px-6 py-4 text-sm text-slate-500">Cargando contactos...</p>}
          {apiError && <p role="alert" className="m-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{apiError}</p>}
          <table className="w-full min-w-[700px] text-left">
            <thead className="bg-slate-50/80 text-[10px] font-bold uppercase tracking-wider text-slate-400">
              <tr><th className="px-5 py-3">Contacto</th><th className="px-4 py-3">Estado comercial</th><th className="px-4 py-3">Etiquetas</th><th className="px-4 py-3">Responsable</th><th className="px-4 py-3">Teléfono</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredContacts.map((contact) => (
                <tr key={contact.id} className="transition-colors hover:bg-slate-50/70">
                  <td className="px-5 py-4"><button type="button" onClick={() => openEdit(contact.id)} className="flex items-center gap-3 text-left"><span className="flex h-9 w-9 items-center justify-center rounded-full bg-gradient-to-br from-blue-100 to-cyan-100 text-[11px] font-bold text-blue-800">{contact.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><span><span className="block text-xs font-semibold text-slate-800">{contact.fullName}</span><span className="mt-0.5 block text-[11px] text-slate-400">{contact.email}</span></span></button></td>
                  <td className="px-4 py-4"><span className="rounded-full bg-blue-50 px-2.5 py-1 text-[10px] font-semibold text-blue-700">{contact.commercialStatus}</span></td>
                  <td className="px-4 py-4"><div className="flex gap-1.5">{contact.tags.map((tag) => <span key={tag} className="rounded-md bg-slate-100 px-2 py-1 text-[10px] text-slate-600">{tag}</span>)}</div></td>
                  <td className="px-4 py-4 text-xs text-slate-600">{contact.assignedToName || <span className="text-slate-400">Sin asignar</span>}</td>
                  <td className="px-4 py-4 text-xs text-slate-500">{contact.phone}</td>
                  <td className="px-4 py-4">
                    <button
                      type="button"
                      onClick={() => setConversationTarget({ id: Number(contact.id), name: contact.fullName })}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-blue-200 bg-blue-50 px-2.5 py-1.5 text-[11px] font-semibold text-blue-700 hover:bg-blue-100"
                    >
                      <MessageSquare size={13} /> Iniciar conversación
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {filteredContacts.length === 0 && <p className="px-6 py-12 text-center text-sm text-slate-400">No se encontraron contactos para estos filtros.</p>}
        </div>
        <div className="flex items-center justify-between border-t border-slate-100 px-5 py-3 text-[11px] text-slate-400">
          <span>Mostrando {filteredContacts.length} de {totalElements}</span>
          <div className="flex items-center gap-2">
            <button type="button" disabled={page === 0} onClick={() => setPage((current) => Math.max(0, current - 1))} className="rounded border border-slate-200 px-2 py-1 disabled:opacity-40">Anterior</button>
            <span>{totalPages === 0 ? 0 : page + 1} / {totalPages}</span>
            <button type="button" disabled={page + 1 >= totalPages} onClick={() => setPage((current) => current + 1)} className="rounded border border-slate-200 px-2 py-1 disabled:opacity-40">Siguiente</button>
          </div>
        </div>
      </div>
      <ContactFormModal
        open={formOpen}
        contact={editing}
        stages={stages}
        tags={tags}
        users={users}
        onClose={() => { setFormOpen(false); setEditing(null); }}
        onSubmit={saveContact}
        onDelete={editing ? deleteEditingContact : undefined}
      />

      {conversationTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/45 p-4" onClick={() => setConversationTarget(null)}>
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-semibold text-slate-800">Iniciar conversación</h3>
            <p className="mt-2 text-sm text-slate-600">
              Elige el canal para iniciar la conversación con <span className="font-semibold text-slate-800">{conversationTarget.name}</span>.
            </p>
            <div className="mt-5 grid grid-cols-1 gap-3 sm:grid-cols-2">
              <button type="button" onClick={() => startConversation('WHATSAPP')} className="inline-flex items-center justify-center gap-2 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-semibold text-emerald-700 hover:bg-emerald-100">
                <MessageSquare size={16} /> WhatsApp
              </button>
              <button type="button" onClick={() => startConversation('EMAIL')} className="inline-flex items-center justify-center gap-2 rounded-lg border border-blue-200 bg-blue-50 px-4 py-3 text-sm font-semibold text-blue-700 hover:bg-blue-100">
                <Mail size={16} /> Correo
              </button>
            </div>
            <div className="mt-5 flex justify-end">
              <button type="button" onClick={() => setConversationTarget(null)} className="rounded-lg border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-50">
                Cancelar
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
