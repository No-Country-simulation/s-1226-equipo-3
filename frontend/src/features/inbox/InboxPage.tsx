import { ArrowUpRight, Mail, MessageCircle, Plus, RefreshCw, Search } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../../shared/components/PageHeader';
import { createConversation, listConversations, listMessages, sendMessage, type Conversation, type Message } from '../../shared/api/conversations';
import { getContact, listContacts } from '../../shared/api/contacts';
import { ApiError } from '../../shared/api/client';

export function InboxPage() {
  const navigate = useNavigate();
  const [query, setQuery] = useState('');
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [activeId, setActiveId] = useState<number | null>(null);
  const [thread, setThread] = useState<Message[]>([]);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const reloadConversations = () => {
    setLoading(true);
    return listConversations({ q: query || undefined, page: 0, size: 50 })
      .then((result) => { setConversations(result.content); setActiveId((current) => current ?? result.content[0]?.id ?? null); setError(''); })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar conversaciones'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { reloadConversations(); }, [query]);

  const openContact = async () => {
    if (!selected) return;
    try {
      const contact = await getContact(selected.contactId);
      navigate(`/contacts/${contact.type === 'LEAD' ? 'leads' : 'clients'}?edit=${contact.id}`);
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo cargar el contacto');
    }
  };

  useEffect(() => {
    if (activeId === null) return;
    listMessages(activeId).then((result) => setThread(result.content)).catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar mensajes'));
  }, [activeId]);

  const selected = useMemo(() => conversations.find((item) => item.id === activeId) || null, [conversations, activeId]);

  const newConversation = async () => {
    try {
      const contacts = await listContacts({ page: 0, size: 1 });
      if (contacts.content[0]) {
        const contact = contacts.content[0];
        const conversation = await createConversation(contact.id, contact.email ? 'EMAIL' : 'WHATSAPP');
        setConversations((current) => [conversation, ...current]);
        setActiveId(conversation.id);
      } else {
        setError('Crea un contacto antes de abrir una conversación');
      }
    } catch (exception) {
      if (exception instanceof ApiError) {
        if (exception.problem.code === 'CONFLICT') {
          const result = await listConversations({ page: 0, size: 50 });
          setConversations(result.content);
          if (result.content[0]) setActiveId(result.content[0].id);
          setError('');
          return;
        }
      }
      setError(exception instanceof Error ? exception.message : 'No se pudo crear la conversación');
    }
  };

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (activeId === null || !draft.trim()) return;
    try {
      const message = await sendMessage(activeId, draft.trim());
      setThread((current) => [message, ...current]);
      setDraft('');
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo enviar el mensaje');
    }
  };

  return (
    <>
      <PageHeader eyebrow="Conversaciones" title="Bandeja omnicanal" description="Sigue cada conversación de WhatsApp y correo desde un solo lugar." action={<button type="button" onClick={newConversation} className="primary-button"><Plus size={16} /> Nueva conversación</button>} />
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
      <section className="grid min-h-[560px] overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm shadow-slate-100/70 lg:grid-cols-[320px_1fr]">
        <div className="border-b border-slate-100 lg:border-b-0 lg:border-r">
          <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><h2 className="text-sm font-bold">Conversaciones <span className="ml-1 rounded-full bg-blue-50 px-2 py-0.5 text-[11px] text-blue-700">{conversations.length}</span></h2><button type="button" onClick={reloadConversations} aria-label="Recargar conversaciones" title="Recargar conversaciones" className="text-slate-400 hover:text-slate-600"><RefreshCw size={17} /></button></div>
          <div className="px-4 py-3"><div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-slate-400"><Search size={15} /><input aria-label="Buscar conversación" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar contacto..." className="w-full bg-transparent text-xs text-slate-700 outline-none" /></div></div>
          <div className="max-h-[420px] overflow-y-auto">
            {loading && <p className="px-5 py-8 text-center text-xs text-slate-400">Cargando conversaciones...</p>}
            {conversations.map((conversation) => (
              <button key={conversation.id} onClick={() => setActiveId(conversation.id)} className={`flex w-full gap-3 border-l-2 px-4 py-4 text-left transition-colors ${activeId === conversation.id ? 'border-blue-600 bg-blue-50/60' : 'border-transparent hover:bg-slate-50'}`}>
                <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-100 to-cyan-100 text-xs font-bold text-blue-800">{conversation.contactName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span>
                <span className="min-w-0 flex-1"><span className="block truncate text-sm font-semibold text-slate-800">{conversation.contactName}</span><span className="mt-2 flex items-center gap-1 text-[10px] font-medium text-slate-400">{conversation.channel === 'EMAIL' ? <Mail size={12} /> : <MessageCircle size={12} />}{conversation.channel === 'EMAIL' ? 'Correo' : 'WhatsApp'}</span></span>
              </button>
            ))}
            {!loading && conversations.length === 0 && <p className="px-5 py-8 text-center text-xs text-slate-400">No hay conversaciones para mostrar.</p>}
          </div>
        </div>
        <div className="flex min-h-[490px] flex-col">
          {selected ? (
            <>
              <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><div className="flex items-center gap-3"><span className="flex h-10 w-10 items-center justify-center rounded-full bg-cyan-100 text-xs font-bold text-cyan-800">{selected.contactName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><div><p className="text-sm font-bold">{selected.contactName}</p><p className="mt-0.5 text-xs text-slate-500">{selected.channel}</p></div></div><button type="button" onClick={openContact} className="flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50">Ver contacto <ArrowUpRight size={14} /></button></div>
              <div className="flex flex-1 flex-col justify-end gap-4 bg-slate-50/60 p-5">
                {thread.map((message) => <div key={message.id} className={`max-w-[78%] rounded-2xl px-4 py-3 text-sm leading-relaxed shadow-sm ${message.direction === 'OUTBOUND' ? 'ml-auto rounded-br-md bg-blue-600 text-white' : 'rounded-bl-md border border-slate-100 bg-white text-slate-700'}`}><p>{message.body}</p><p className="mt-2 text-[10px] opacity-70">{message.deliveryStatus}</p></div>)}
                {thread.length === 0 && <p className="text-center text-sm text-slate-400">Sin mensajes.</p>}
              </div>
              <form className="m-4 flex items-center gap-3 rounded-xl border border-slate-200 bg-white p-2.5" onSubmit={submit}><input aria-label="Escribe un mensaje" value={draft} onChange={(event) => setDraft(event.target.value)} placeholder="Escribe un mensaje..." className="min-w-0 flex-1 bg-transparent px-2 text-sm outline-none" /><button type="submit" className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-600 text-white" aria-label="Enviar mensaje"><ArrowUpRight size={17} /></button></form>
            </>
          ) : <div className="flex flex-1 items-center justify-center text-sm text-slate-400">Selecciona una conversación.</div>}
        </div>
      </section>
    </>
  );
}
