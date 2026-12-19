import { useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';

const sections = ['Equipo', 'Canales', 'Funnel', 'Etiquetas', 'Plantillas', 'Reglas'] as const;
type SettingsSection = (typeof sections)[number];

export function SettingsPage() {
  const { currentOrganization } = useTenantAuth();
  const [section, setSection] = useState<SettingsSection>('Equipo');
  const settings = currentOrganization.settings;

  return (
    <>
      <PageHeader eyebrow="Administración" title="Configuración de empresa" description={`Preferencias y recursos aislados para ${currentOrganization.name}.`} />
      <div className="grid gap-5 lg:grid-cols-[220px_1fr]">
        <nav className="flex gap-1 overflow-x-auto rounded-2xl border border-slate-200 bg-white p-2 shadow-sm lg:flex-col lg:self-start">
          {sections.map((item) => <button key={item} onClick={() => setSection(item)} className={`whitespace-nowrap rounded-lg px-3 py-2.5 text-left text-xs font-semibold transition-colors ${section === item ? 'bg-blue-50 text-blue-700' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-800'}`}>{item}</button>)}
        </nav>
        <section className="min-h-80 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm shadow-slate-100/70 sm:p-6">
          <div className="border-b border-slate-100 pb-4"><h2 className="text-sm font-bold">{section}</h2><p className="mt-1 text-xs text-slate-400">{section === 'Equipo' ? 'Usuarios y roles con acceso a esta empresa.' : section === 'Canales' ? 'Estado de las conexiones de comunicación.' : `Recursos de ${section.toLowerCase()} disponibles para el equipo.`}</p></div>
          {section === 'Equipo' && <div className="mt-5 space-y-3">{[{ name: 'Alex Administrador', email: 'admin@startupcrm.dev', role: 'Administrador' }, { name: 'Sam Agente', email: 'agente@startupcrm.dev', role: 'Agente comercial' }].map((user) => <div key={user.email} className="flex items-center justify-between rounded-xl border border-slate-100 p-3"><div><p className="text-xs font-semibold">{user.name}</p><p className="mt-1 text-[11px] text-slate-400">{user.email}</p></div><span className="rounded-full bg-slate-100 px-2.5 py-1 text-[10px] font-medium text-slate-600">{user.role}</span></div>)}</div>}
          {section === 'Canales' && <div className="mt-5 grid gap-3 sm:grid-cols-2">{Object.entries(settings.channels).map(([key, channel]) => <div key={key} className="rounded-xl border border-slate-100 p-4"><div className="flex items-center justify-between"><p className="text-xs font-semibold capitalize">{channel.label}</p><span className={`rounded-full px-2 py-1 text-[10px] font-semibold ${channel.connected ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>{channel.connected ? 'Conectado' : 'Pendiente'}</span></div><p className="mt-3 text-[11px] text-slate-400">{key === 'whatsapp' ? 'Mensajería WhatsApp Business' : 'Correo electrónico comercial'}</p></div>)}</div>}
          {section === 'Funnel' && <div className="mt-5 space-y-2">{settings.funnelStatuses.map((status, index) => <div key={status} className="flex items-center gap-3 rounded-lg bg-slate-50 px-3 py-3"><span className="flex h-6 w-6 items-center justify-center rounded-full bg-blue-100 text-[10px] font-bold text-blue-700">{index + 1}</span><span className="text-xs font-medium text-slate-700">{status}</span></div>)}</div>}
          {section === 'Etiquetas' && <div className="mt-5 flex flex-wrap gap-2">{settings.availableTags.map((tag) => <span key={tag} className="rounded-lg bg-cyan-50 px-3 py-2 text-xs font-medium text-cyan-800">{tag}</span>)}</div>}
          {section === 'Plantillas' && <div className="mt-5 grid gap-3 sm:grid-cols-2">{['Primer contacto', 'Seguimiento de propuesta'].map((template, index) => <div key={template} className="rounded-xl border border-slate-100 p-4"><p className="text-xs font-semibold">{template}</p><p className="mt-2 text-[11px] leading-relaxed text-slate-500">{index === 0 ? 'Hola {{nombre}}, gracias por contactarnos. ¿En qué podemos ayudarte?' : 'Hola {{nombre}}, quería saber si pudiste revisar la propuesta que te enviamos.'}</p><span className="mt-3 inline-block rounded bg-slate-100 px-2 py-1 text-[9px] uppercase tracking-wide text-slate-500">{index === 0 ? 'WhatsApp' : 'Correo'}</span></div>)}</div>}
          {section === 'Reglas' && <div className="mt-5 rounded-xl border border-dashed border-slate-200 p-8 text-center"><p className="text-xs font-semibold text-slate-700">Reglas comerciales</p><p className="mt-1 text-[11px] text-slate-400">Configura automatizaciones para el equipo de {currentOrganization.name}.</p></div>}
        </section>
      </div>
    </>
  );
}
