import { useEffect, useState, type FormEvent } from 'react';
import { X } from 'lucide-react';
import type { ContactCreateRequest, ContactResponse, ContactUpdateRequest } from '../../shared/api/contacts';
import type { FunnelStage, TagResponse, UserResponse } from '../../shared/api/config';

interface Props {
  open: boolean;
  contact?: ContactResponse | null;
  stages: FunnelStage[];
  tags: TagResponse[];
  users: UserResponse[];
  onClose: () => void;
  onSubmit: (request: ContactCreateRequest | ContactUpdateRequest) => Promise<void>;
  onDelete?: () => Promise<void>;
}

export function ContactFormModal({ open, contact, stages, tags, users, onClose, onSubmit, onDelete }: Props) {
  const [firstName, setFirstName] = useState(contact?.firstName || '');
  const [lastName, setLastName] = useState(contact?.lastName || '');
  const [email, setEmail] = useState(contact?.email || '');
  const [phone, setPhone] = useState(contact?.phone || '');
  const [company, setCompany] = useState(contact?.company || '');
  const [notes, setNotes] = useState(contact?.notes || '');
  const [type, setType] = useState<'LEAD' | 'CUSTOMER'>(contact?.type || 'LEAD');
  const [stageId, setStageId] = useState<number>(contact?.stageId || stages[0]?.id || 0);
  const [assignedToUserId, setAssignedToUserId] = useState<number | undefined>(contact?.assignedToUserId || undefined);
  const [tagIds, setTagIds] = useState<number[]>(contact?.tags.map((tag) => tag.id) || []);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    setFirstName(contact?.firstName || '');
    setLastName(contact?.lastName || '');
    setEmail(contact?.email || '');
    setPhone(contact?.phone || '');
    setCompany(contact?.company || '');
    setNotes(contact?.notes || '');
    setType(contact?.type || 'LEAD');
    setStageId(contact?.stageId || stages[0]?.id || 0);
    setAssignedToUserId(contact?.assignedToUserId || undefined);
    setTagIds(contact?.tags.map((tag) => tag.id) || []);
  }, [contact, open, stages]);

  if (!open) return null;

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await onSubmit({
        firstName,
        lastName: lastName || undefined,
        email: email || undefined,
        phone: phone || undefined,
        company: company || undefined,
        notes: notes || undefined,
        type,
        stageId,
        assignedToUserId,
        tagIds,
      });
      onClose();
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'No se pudo guardar el contacto');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/30 p-4" role="dialog" aria-modal="true" aria-labelledby="contact-form-title">
      <form onSubmit={submit} className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-xl">
        <div className="flex items-center justify-between">
          <h2 id="contact-form-title" className="text-lg font-bold text-slate-900">{contact ? 'Editar contacto' : 'Añadir contacto'}</h2>
          <button type="button" onClick={onClose} aria-label="Cerrar" className="rounded-lg p-2 text-slate-400 hover:bg-slate-100"><X size={18} /></button>
        </div>
        <div className="mt-5 grid gap-4 sm:grid-cols-2">
          <label className="text-sm font-medium text-slate-700">Nombre<input required value={firstName} onChange={(event) => setFirstName(event.target.value)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <label className="text-sm font-medium text-slate-700">Apellido<input value={lastName} onChange={(event) => setLastName(event.target.value)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <label className="text-sm font-medium text-slate-700">Email<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <label className="text-sm font-medium text-slate-700">Teléfono<input value={phone} onChange={(event) => setPhone(event.target.value)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <label className="text-sm font-medium text-slate-700">Empresa<input value={company} onChange={(event) => setCompany(event.target.value)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <label className="text-sm font-medium text-slate-700">Tipo<select value={type} onChange={(event) => setType(event.target.value as 'LEAD' | 'CUSTOMER')} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm"><option value="LEAD">Lead</option><option value="CUSTOMER">Cliente</option></select></label>
          <label className="text-sm font-medium text-slate-700">Etapa<select required value={stageId} onChange={(event) => setStageId(Number(event.target.value))} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm">{stages.filter((stage) => stage.isActive).map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}</select></label>
          <label className="text-sm font-medium text-slate-700">Responsable<select value={assignedToUserId || ''} onChange={(event) => setAssignedToUserId(event.target.value ? Number(event.target.value) : undefined)} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm"><option value="">Sin asignar</option>{users.filter((user) => user.active).map((user) => <option key={user.id} value={user.id}>{user.fullName}</option>)}</select></label>
          <label className="text-sm font-medium text-slate-700 sm:col-span-2">Notas<textarea value={notes} onChange={(event) => setNotes(event.target.value)} rows={3} className="mt-1.5 w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm" /></label>
          <fieldset className="sm:col-span-2"><legend className="text-sm font-medium text-slate-700">Etiquetas</legend><div className="mt-2 flex flex-wrap gap-2">{tags.map((tag) => <label key={tag.id} className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm"><input type="checkbox" checked={tagIds.includes(tag.id)} onChange={(event) => setTagIds((current) => event.target.checked ? [...current, tag.id] : current.filter((id) => id !== tag.id))} />{tag.name}</label>)}</div></fieldset>
        </div>
        {error && <p role="alert" className="mt-4 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
        <div className="mt-6 flex items-center justify-between gap-2">
          {contact && onDelete ? <button type="button" disabled={deleting} onClick={async () => { setDeleting(true); try { await onDelete(); onClose(); } catch (exception) { setError(exception instanceof Error ? exception.message : 'No se pudo borrar el contacto'); } finally { setDeleting(false); } }} className="rounded-lg border border-red-200 px-4 py-2.5 text-sm font-semibold text-red-700">{deleting ? 'Borrando...' : 'Eliminar'}</button> : <span />}
          <div className="flex gap-2"><button type="button" onClick={onClose} className="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-600">Cancelar</button><button type="submit" disabled={submitting || stageId === 0} className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-60">{submitting ? 'Guardando...' : 'Guardar'}</button></div>
        </div>
      </form>
    </div>
  );
}
