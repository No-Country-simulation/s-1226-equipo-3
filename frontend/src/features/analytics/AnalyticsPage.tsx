import { ArrowDownRight, ArrowUpRight, ContactRound, Mail, MessageCircle, UsersRound } from 'lucide-react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import { StatCard } from '../../shared/components/StatCard';

export function AnalyticsPage() {
  const { contacts, messages, tasks, currentOrganization } = useTenantAuth();
  const leads = contacts.filter((contact) => contact.type === 'lead').length;
  const clients = contacts.filter((contact) => contact.type === 'client').length;
  const completedTasks = tasks.filter((task) => task.completed).length;

  return (
    <>
      <PageHeader eyebrow="Resumen de rendimiento" title="Métricas generales" description={`Indicadores comerciales de ${currentOrganization.name}.`} action={<select aria-label="Periodo" className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-semibold text-slate-600 outline-none"><option>Últimos 30 días</option><option>Esta semana</option><option>Este año</option></select>} />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Contactos activos" value={`${contacts.length}`} change="+12.8% vs. periodo anterior" icon={ContactRound} tone="blue" />
        <StatCard label="Leads nuevos" value={`${leads}`} change="+8.2% vs. periodo anterior" icon={UsersRound} tone="cyan" />
        <StatCard label="Mensajes enviados" value={`${messages.length * 24}`} change="+18.4% vs. periodo anterior" icon={MessageCircle} tone="violet" />
        <StatCard label="Tasa de respuesta" value={`${Math.round((completedTasks / Math.max(tasks.length, 1)) * 100)}%`} change="Seguimientos completados" icon={Mail} tone="amber" />
      </div>
      <div className="mt-5 grid gap-5 xl:grid-cols-[1.4fr_1fr]">
        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm shadow-slate-100/70 sm:p-6">
          <div className="flex items-start justify-between"><div><h2 className="text-sm font-bold">Actividad de contactos</h2><p className="mt-1 text-xs text-slate-400">Interacciones durante los últimos 7 días</p></div><span className="flex items-center gap-1 text-xs font-semibold text-emerald-600"><ArrowUpRight size={14} /> 16.8%</span></div>
          <div className="mt-8 flex h-52 items-end justify-between gap-3 border-b border-l border-slate-100 px-3 pb-0 pt-3">
            {[42, 63, 48, 76, 57, 91, 70].map((height, index) => <div key={index} className="flex h-full flex-1 items-end justify-center gap-1"><div className="w-2/5 rounded-t-md bg-blue-200" style={{ height: `${height * 0.63}%` }} /><div className="w-2/5 rounded-t-md bg-gradient-to-t from-blue-600 to-cyan-500" style={{ height: `${height}%` }} /></div>)}
          </div>
          <div className="ml-3 mt-2 flex justify-between text-[10px] text-slate-400">{['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'].map((day) => <span key={day}>{day}</span>)}</div>
          <div className="mt-5 flex gap-5 text-[10px] text-slate-500"><span className="flex items-center gap-1.5"><i className="h-2 w-2 rounded-sm bg-blue-600" />Conversaciones</span><span className="flex items-center gap-1.5"><i className="h-2 w-2 rounded-sm bg-blue-200" />Contactos nuevos</span></div>
        </section>
        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm shadow-slate-100/70 sm:p-6">
          <h2 className="text-sm font-bold">Embudo comercial</h2><p className="mt-1 text-xs text-slate-400">Contactos por estado</p>
          <div className="mt-6 space-y-5">{currentOrganization.settings.funnelStatuses.map((stage, index) => {
            const count = contacts.filter((contact) => contact.commercialStatus === stage).length;
            const width = Math.max(count / Math.max(leads + clients, 1) * 100, 8);
            return <div key={stage}><div className="mb-2 flex justify-between text-xs"><span className="font-medium text-slate-600">{stage}</span><span className="text-slate-400">{count}</span></div><div className="h-2 overflow-hidden rounded-full bg-slate-100"><div className={`h-full rounded-full ${index === 0 ? 'bg-cyan-500' : index === 1 ? 'bg-blue-500' : index === 2 ? 'bg-indigo-500' : 'bg-violet-500'}`} style={{ width: `${width}%` }} /></div></div>;
          })}</div>
          <div className="mt-7 flex items-center justify-between rounded-xl bg-slate-50 p-3"><div><p className="text-[10px] text-slate-400">Clientes actuales</p><p className="mt-0.5 text-sm font-bold">{clients} <span className="text-[10px] font-medium text-slate-400">de {contacts.length}</span></p></div><span className="flex items-center gap-1 text-[10px] font-semibold text-rose-500"><ArrowDownRight size={13} /> 2.4%</span></div>
        </section>
      </div>
    </>
  );
}
