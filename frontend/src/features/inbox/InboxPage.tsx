import { ArrowUpRight, Mail, MessageCircle, MoreHorizontal, Plus, Search } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';

export function InboxPage() {
  const { contacts, messages } = useTenantAuth();
  const [query, setQuery] = useState('');
  const [activeContactId, setActiveContactId] = useState(contacts[0]?.id ?? '');
  useEffect(() => {
    setActiveContactId(contacts[0]?.id ?? '');
  }, [contacts]);
  const visibleContacts = useMemo(
    () => contacts.filter((contact) => {
      const message = messages.find((item) => item.contactId === contact.id);
      return message && contact.fullName.toLowerCase().includes(query.toLowerCase());
    }),
    [contacts, messages, query],
  );
  const selectedContact = contacts.find(({ id }) => id === activeContactId);
  const thread = messages.filter((message) => message.contactId === activeContactId);

  return (
    <>
      <PageHeader eyebrow="Conversaciones" title="Bandeja omnicanal" description="Sigue cada conversación de WhatsApp y correo desde un solo lugar." action={<button className="primary-button"><Plus size={16} /> Nueva conversación</button>} />
      <section className="grid min-h-[560px] overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70 lg:grid-cols-[320px_1fr]">
        <div className="border-b border-slate-100 lg:border-b-0 lg:border-r">
          <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
            <h2 className="text-sm font-bold">Conversaciones <span className="ml-1 rounded-full bg-blue-50 px-2 py-0.5 text-[11px] text-blue-700">{visibleContacts.length}</span></h2>
            <button aria-label="Más opciones" className="text-slate-400"><MoreHorizontal size={19} /></button>
          </div>
          <div className="px-4 py-3">
            <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-slate-400">
              <Search size={15} />
              <input aria-label="Buscar conversación" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar contacto..." className="w-full bg-transparent text-xs text-slate-700 outline-none placeholder:text-slate-400" />
            </div>
          </div>
          <div className="max-h-[420px] overflow-y-auto">
            {visibleContacts.map((contact) => {
              const latestMessage = messages.find((item) => item.contactId === contact.id);
              const isSelected = contact.id === activeContactId;
              return (
                <button key={contact.id} onClick={() => setActiveContactId(contact.id)} className={`flex w-full gap-3 border-l-2 px-4 py-4 text-left transition-colors ${isSelected ? 'border-blue-600 bg-blue-50/60' : 'border-transparent hover:bg-slate-50'}`}>
                  <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-100 to-cyan-100 text-xs font-bold text-blue-800">{contact.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span>
                  <span className="min-w-0 flex-1">
                    <span className="flex items-center justify-between gap-2"><span className="truncate text-sm font-semibold text-slate-800">{contact.fullName}</span><span className="text-[10px] text-slate-400">{latestMessage?.channel === 'email' ? '10:24' : '09:42'}</span></span>
                    <span className="mt-1 block truncate text-xs text-slate-500">{latestMessage?.body}</span>
                    <span className="mt-2 flex items-center gap-1 text-[10px] font-medium text-slate-400">{latestMessage?.channel === 'email' ? <Mail size={12} /> : <MessageCircle size={12} />}{latestMessage?.channel === 'email' ? 'Correo' : 'WhatsApp'}</span>
                  </span>
                </button>
              );
            })}
            {visibleContacts.length === 0 && <p className="px-5 py-8 text-center text-xs text-slate-400">No hay conversaciones para mostrar.</p>}
          </div>
        </div>
        <div className="flex min-h-[490px] flex-col">
          {selectedContact ? (
            <>
              <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
                <div className="flex items-center gap-3">
                  <span className="flex h-10 w-10 items-center justify-center rounded-full bg-cyan-100 text-xs font-bold text-cyan-800">{selectedContact.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span>
                  <div><p className="text-sm font-bold">{selectedContact.fullName}</p><p className="mt-0.5 text-xs text-slate-500">{selectedContact.email}</p></div>
                </div>
                <button className="flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600">Ver contacto <ArrowUpRight size={14} /></button>
              </div>
              <div className="flex flex-1 flex-col justify-end gap-4 bg-slate-50/60 p-5">
                <p className="mx-auto rounded-full bg-white px-3 py-1 text-[10px] text-slate-400 shadow-sm">Hoy</p>
                {thread.map((message) => (
                  <div key={message.id} className={`max-w-[78%] rounded-2xl px-4 py-3 text-sm leading-relaxed shadow-sm ${message.direction === 'outbound' ? 'ml-auto rounded-br-md bg-blue-600 text-white' : 'rounded-bl-md border border-slate-100 bg-white text-slate-700'}`}>
                    <p>{message.body}</p>
                    <p className={`mt-2 text-[10px] ${message.direction === 'outbound' ? 'text-blue-100' : 'text-slate-400'}`}>{message.channel === 'email' ? 'Correo electrónico' : 'WhatsApp'} · 10:24</p>
                  </div>
                ))}
              </div>
              <form className="m-4 flex items-center gap-3 rounded-xl border border-slate-200 bg-white p-2.5" onSubmit={(event) => event.preventDefault()}>
                <input aria-label="Escribe un mensaje" placeholder="Escribe un mensaje..." className="min-w-0 flex-1 bg-transparent px-2 text-sm outline-none placeholder:text-slate-400" />
                <button type="submit" className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-600 text-white hover:bg-blue-700" aria-label="Enviar mensaje"><ArrowUpRight size={17} /></button>
              </form>
            </>
          ) : <div className="flex flex-1 items-center justify-center text-sm text-slate-400">Selecciona una conversación.</div>}
        </div>
      </section>
    </>
  );
}
