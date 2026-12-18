import { Filter, Plus, Search, SlidersHorizontal } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import type { ContactType } from '../../shared/types/crm.types';
import { PageHeader } from '../../shared/components/PageHeader';

export function ContactsPage({ type }: { type: ContactType }) {
  const { contacts, currentOrganization, savedViews } = useTenantAuth();
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('Todos los estados');
  const [selectedView, setSelectedView] = useState('');
  useEffect(() => {
    setQuery('');
    setStatus('Todos los estados');
    setSelectedView('');
  }, [currentOrganization.id]);
  const title = type === 'lead' ? 'Leads' : 'Clientes';
  const views = savedViews.filter((view) => view.type === type);
  const filteredContacts = useMemo(
    () => contacts.filter((contact) =>
      contact.type === type &&
      (status === 'Todos los estados' || contact.commercialStatus === status) &&
      `${contact.fullName} ${contact.email} ${contact.tags.join(' ')}`.toLowerCase().includes(query.toLowerCase()),
    ),
    [contacts, query, status, type],
  );

  return (
    <>
      <PageHeader eyebrow="Contactos" title={title} description={`Gestiona ${type === 'lead' ? 'oportunidades y nuevos contactos' : 'relaciones con clientes'} de ${currentOrganization.name}.`} action={<button className="primary-button"><Plus size={16} /> Añadir {type === 'lead' ? 'lead' : 'cliente'}</button>} />
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2">
          <label className="flex min-w-56 items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-slate-400 shadow-sm">
            <Search size={15} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar contactos..." className="w-full bg-transparent text-xs outline-none placeholder:text-slate-400" />
          </label>
          <label className="relative">
            <span className="sr-only">Filtrar por estado</span>
            <select value={status} onChange={(event) => setStatus(event.target.value)} className="appearance-none rounded-lg border border-slate-200 bg-white py-2.5 pl-9 pr-9 text-xs font-medium text-slate-600 shadow-sm outline-none focus:border-blue-400">
              <option>Todos los estados</option>
              {currentOrganization.settings.funnelStatuses.map((item) => <option key={item}>{item}</option>)}
              {type === 'client' && <option>Activo</option>}
            </select>
            <Filter size={14} className="pointer-events-none absolute left-3 top-2.5 text-slate-400" />
          </label>
          <button className="flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-medium text-slate-600 shadow-sm"><SlidersHorizontal size={14} /> Filtros</button>
        </div>
        <label className="flex items-center gap-2 text-xs text-slate-500">
          <span>Vista guardada</span>
          <select aria-label="Vista guardada" value={selectedView} onChange={(event) => {
            const view = views.find((item) => item.id === event.target.value);
            setSelectedView(event.target.value);
            setStatus(view?.status ?? 'Todos los estados');
          }} className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 font-medium text-slate-700 outline-none">
            <option value="">Todas las vistas</option>
            {views.map((view) => <option key={view.id} value={view.id}>{view.name}</option>)}
          </select>
        </label>
      </div>
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70">
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
          <p className="text-sm font-bold text-slate-800">{title} <span className="ml-1 font-medium text-slate-400">{filteredContacts.length}</span></p>
          <button className="text-xs font-semibold text-blue-600 hover:text-blue-700">Exportar CSV</button>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full min-w-[700px] text-left">
            <thead className="bg-slate-50/80 text-[10px] font-bold uppercase tracking-wider text-slate-400">
              <tr><th className="px-5 py-3">Contacto</th><th className="px-4 py-3">Estado comercial</th><th className="px-4 py-3">Etiquetas</th><th className="px-4 py-3">Responsable</th><th className="px-4 py-3">Teléfono</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredContacts.map((contact) => (
                <tr key={contact.id} className="transition-colors hover:bg-slate-50/70">
                  <td className="px-5 py-4"><div className="flex items-center gap-3"><span className="flex h-9 w-9 items-center justify-center rounded-full bg-gradient-to-br from-blue-100 to-cyan-100 text-[11px] font-bold text-blue-800">{contact.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><span><span className="block text-xs font-semibold text-slate-800">{contact.fullName}</span><span className="mt-0.5 block text-[11px] text-slate-400">{contact.email}</span></span></div></td>
                  <td className="px-4 py-4"><span className="rounded-full bg-blue-50 px-2.5 py-1 text-[10px] font-semibold text-blue-700">{contact.commercialStatus}</span></td>
                  <td className="px-4 py-4"><div className="flex gap-1.5">{contact.tags.map((tag) => <span key={tag} className="rounded-md bg-slate-100 px-2 py-1 text-[10px] text-slate-600">{tag}</span>)}</div></td>
                  <td className="px-4 py-4 text-xs text-slate-600">{contact.assignedToUserId ? 'Sam Agente' : <span className="text-slate-400">Sin asignar</span>}</td>
                  <td className="px-4 py-4 text-xs text-slate-500">{contact.phone}</td>
                </tr>
              ))}
            </tbody>
          </table>
          {filteredContacts.length === 0 && <p className="px-6 py-12 text-center text-sm text-slate-400">No se encontraron contactos para estos filtros.</p>}
        </div>
        <div className="flex items-center justify-between border-t border-slate-100 px-5 py-3 text-[11px] text-slate-400"><span>Mostrando {filteredContacts.length} de {contacts.filter((contact) => contact.type === type).length}</span><span>Datos de {currentOrganization.name}</span></div>
      </div>
    </>
  );
}
