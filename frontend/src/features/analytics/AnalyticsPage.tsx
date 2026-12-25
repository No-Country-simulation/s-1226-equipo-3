import { ArrowDownRight, ArrowUpRight, ContactRound, Mail, MessageCircle, UsersRound } from 'lucide-react';
import { useEffect, useState } from 'react';
import { PageHeader } from '../../shared/components/PageHeader';
import { StatCard } from '../../shared/components/StatCard';
import { dashboardFunnel, dashboardSummary, type DashboardSummary, type FunnelCount } from '../../shared/api/dashboard';

export function AnalyticsPage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [funnel, setFunnel] = useState<FunnelCount[]>([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([dashboardSummary(), dashboardFunnel()])
      .then(([summaryData, funnelData]) => { setSummary(summaryData); setFunnel(funnelData); })
      .catch((exception) => setError(exception instanceof Error ? exception.message : 'No se pudieron cargar métricas'));
  }, []);

  return (
    <>
      <PageHeader eyebrow="Resumen de rendimiento" title="Métricas generales" description="Indicadores comerciales de la empresa." action={<select aria-label="Periodo" className="rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-xs font-semibold text-slate-600 outline-none"><option>Últimos 30 días</option><option>Esta semana</option><option>Este año</option></select>} />
      {error && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Contactos activos" value={`${summary?.activeContacts ?? 0}`} change="Datos reales" icon={ContactRound} tone="blue" />
        <StatCard label="Leads nuevos" value={`${summary?.leads ?? 0}`} change="Datos reales" icon={UsersRound} tone="cyan" />
        <StatCard label="Mensajes enviados" value={`${summary?.messagesSent ?? 0}`} change="Datos reales" icon={MessageCircle} tone="violet" />
        <StatCard label="Tasa de respuesta" value={`${Math.round((summary?.responseRate ?? 0) * 100)}%`} change="Datos reales" icon={Mail} tone="amber" />
      </div>
      <div className="mt-5 grid gap-5 xl:grid-cols-[1.4fr_1fr]">
        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6"><div className="flex items-start justify-between"><div><h2 className="text-sm font-bold">Actividad de contactos</h2><p className="mt-1 text-xs text-slate-400">Datos del dashboard</p></div><span className="flex items-center gap-1 text-xs font-semibold text-emerald-600"><ArrowUpRight size={14} /> En vivo</span></div></section>
        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6"><h2 className="text-sm font-bold">Embudo comercial</h2><p className="mt-1 text-xs text-slate-400">Contactos por estado</p><div className="mt-6 space-y-5">{funnel.map((item) => <div key={item.stageId}><div className="mb-2 flex justify-between text-xs"><span className="font-medium text-slate-600">{item.name}</span><span className="text-slate-400">{item.count}</span></div><div className="h-2 overflow-hidden rounded-full bg-slate-100"><div className="h-full rounded-full bg-blue-500" style={{ width: `${Math.max(item.count / Math.max(summary?.activeContacts || 1, 1) * 100, 5)}%` }} /></div></div>)}</div><div className="mt-7 flex items-center justify-between rounded-xl bg-slate-50 p-3"><div><p className="text-[10px] text-slate-400">Clientes actuales</p><p className="mt-0.5 text-sm font-bold">{summary?.customers ?? 0}</p></div><span className="flex items-center gap-1 text-[10px] font-semibold text-slate-500"><ArrowDownRight size={13} /> {summary?.overdueTasks ?? 0} vencidas</span></div></section>
      </div>
    </>
  );
}
