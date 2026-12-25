import { useEffect, useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import { listFunnelStages, listTags, listUsers, type FunnelStage, type TagResponse, type UserResponse } from '../../shared/api/config';

const sections = ['Equipo', 'Canales', 'Funnel', 'Etiquetas', 'Plantillas', 'Reglas'] as const;
type SettingsSection = (typeof sections)[number];

export function SettingsPage() {
  const { currentOrganization } = useTenantAuth();
  const [section, setSection] = useState<SettingsSection>('Equipo');
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [stages, setStages] = useState<FunnelStage[]>([]);
  const [tags, setTags] = useState<TagResponse[]>([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([listUsers(), listFunnelStages(), listTags()])
      .then(([usersResult, stagesResult, tagsResult]) => { setUsers(usersResult.content); setStages(stagesResult); setTags(tagsResult.content); })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudo cargar configuración'));
  }, []);

  return (
    <>
      <PageHeader eyebrow="Administración" title="Configuración de empresa" description={`Preferencias y recursos aislados para ${currentOrganization.name}.`} />
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
      <div className="grid gap-5 lg:grid-cols-[220px_1fr]">
        <nav className="flex gap-1 overflow-x-auto rounded-2xl border border-slate-200 bg-white p-2 shadow-sm lg:flex-col lg:self-start">{sections.map((item) => <button key={item} onClick={() => setSection(item)} className={`whitespace-nowrap rounded-lg px-3 py-2.5 text-left text-xs font-semibold ${section === item ? 'bg-blue-50 text-blue-700' : 'text-slate-500 hover:bg-slate-50'}`}>{item}</button>)}</nav>
        <section className="min-h-80 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6"><div className="border-b border-slate-100 pb-4"><h2 className="text-sm font-bold">{section}</h2><p className="mt-1 text-xs text-slate-400">Datos reales de la empresa.</p></div>
          {section === 'Equipo' && <div className="mt-5 space-y-3">{users.map((user) => <div key={user.id} className="flex items-center justify-between rounded-xl border border-slate-100 p-3"><div><p className="text-xs font-semibold">{user.fullName}</p><p className="mt-1 text-[11px] text-slate-400">{user.email}</p></div><span className="rounded-full bg-slate-100 px-2.5 py-1 text-[10px] font-medium text-slate-600">{user.role}</span></div>)}</div>}
          {section === 'Funnel' && <div className="mt-5 space-y-2">{stages.map((stage, index) => <div key={stage.id} className="flex items-center gap-3 rounded-lg bg-slate-50 px-3 py-3"><span className="flex h-6 w-6 items-center justify-center rounded-full bg-blue-100 text-[10px] font-bold text-blue-700">{index + 1}</span><span className="text-xs font-medium text-slate-700">{stage.name}</span></div>)}</div>}
          {section === 'Etiquetas' && <div className="mt-5 flex flex-wrap gap-2">{tags.map((tag) => <span key={tag.id} className="rounded-lg bg-cyan-50 px-3 py-2 text-xs font-medium text-cyan-800">{tag.name}</span>)}</div>}
          {section === 'Canales' && <div className="mt-5 grid gap-3 sm:grid-cols-2"><div className="rounded-xl border border-slate-100 p-4"><p className="text-xs font-semibold">WhatsApp</p><p className="mt-2 text-[11px] text-slate-400">Proveedor conectado en backend.</p></div><div className="rounded-xl border border-slate-100 p-4"><p className="text-xs font-semibold">Email</p><p className="mt-2 text-[11px] text-slate-400">Proveedor conectado en backend.</p></div></div>}
          {(section === 'Plantillas' || section === 'Reglas') && <div className="mt-5 rounded-xl border border-dashed border-slate-200 p-8 text-center"><p className="text-xs font-semibold text-slate-700">{section}</p><p className="mt-1 text-[11px] text-slate-400">Disponible para configuración posterior.</p></div>}
        </section>
      </div>
    </>
  );
}
