import {
  ArrowDownRight,
  Calendar,
  Download,
  Filter,
  User,
} from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { useTenantAuth } from '../../app/TenantAuthProvider';
import { PageHeader } from '../../shared/components/PageHeader';
import {
  dashboardSummary,
  dashboardFunnel,
  dashboardMessagesSeries,
  dashboardAgentsPerformance,
  dashboardExport,
} from '../../shared/api/dashboard';
import { listUserDirectory } from '../../shared/api/users';

const PERIOD_OPTIONS = [
  { label: 'Últimos 7 días', days: 7 },
  { label: 'Últimos 30 días', days: 30 },
  { label: 'Últimos 90 días', days: 90 },
];

function useDashboardQuery<T>(load: () => Promise<T>) {
  const [result, setResult] = useState<{ data?: T; error?: string }>({});

  useEffect(() => {
    let active = true;
    load()
      .then((data) => {
        if (active) setResult({ data });
      })
      .catch((exception) => {
        if (active) {
          setResult({ error: exception instanceof Error ? exception.message : 'No se pudieron cargar las métricas' });
        }
      });

    return () => { active = false; };
  }, [load]);

  return result;
}

export function AnalyticsPage() {
  const { currentUser, currentOrganization } = useTenantAuth();
  const [exportError, setExportError] = useState('');
  const [period, setPeriod] = useState(7);
  const [agentId, setAgentId] = useState<number | null>(null);
  const [channel, setChannel] = useState<string>('');

  const { from, to } = useMemo(() => {
    const now = new Date();
    return {
      from: new Date(now.getTime() - period * 24 * 60 * 60 * 1000).toISOString(),
      to: now.toISOString(),
    };
  }, [period]);

  const { data: summary, error: summaryError } = useDashboardQuery(dashboardSummary);
  const { data: funnel = [], error: funnelError } = useDashboardQuery(dashboardFunnel);
  const { data: users = [], error: usersError } = useDashboardQuery(listUserDirectory);

  const loadSeries = useCallback(() => dashboardMessagesSeries({
    from, to, agentId: agentId ?? undefined, channel: channel || undefined,
  }), [from, to, agentId, channel]);
  const loadAgents = useCallback(() => dashboardAgentsPerformance({
    from, to, channel: channel || undefined,
  }), [from, to, channel]);

  const { data: series = [], error: seriesError } = useDashboardQuery(loadSeries);
  const { data: agents = [], error: agentsError } = useDashboardQuery(loadAgents);
  const alertMessage = exportError || summaryError || funnelError || usersError || seriesError || agentsError;

  const handleExport = async () => {
    setExportError('');
    try {
      await dashboardExport('csv');
    } catch (exception) {
      if (exception instanceof TypeError) {
        setExportError('No se pudo descargar el reporte. Revisá la conexión e intentá de nuevo.');
      } else {
        setExportError(exception instanceof Error ? exception.message : 'No se pudo exportar el reporte');
      }
    }
  };

  const totalContacts = summary?.activeContacts || 0;

  // Series data for chart: ensure 7 days with all 4 series
  const days = PERIOD_OPTIONS.find((p) => p.days === period)?.label || 'Últimos 7 días';
  const chartData: Record<string, { WAEnv: number; WARec: number; CorreoEnv: number; CorreoRec: number }> = {};
  series.forEach((point) => {
    const s = point.series;
    chartData[point.date] = {
      WAEnv: s['WA Env.'] || 0,
      WARec: s['WA Rec.'] || 0,
      CorreoEnv: s['Correo Env.'] || 0,
      CorreoRec: s['Correo Rec.'] || 0,
    };
  });
  const chartDates = Object.keys(chartData);

  const responseRatePct = Math.round((summary?.responseRate || 0) * 100);

  return (
    <>
      <PageHeader
        eyebrow="Métricas Comerciales"
        title="Desempeño comercial"
        description={`Omnicanal y conversión para ${currentUser.organizationId ? currentOrganization?.name : 'la empresa'}`}
        action={
          <div className="flex items-center gap-2">
            <span className="px-2 py-1 rounded text-[10px] font-bold text-blue-700 bg-blue-50 border border-blue-100">Solo Admin</span>
            <button type="button" onClick={handleExport} className="flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50">
              <Download size={14} /> Exportar reporte
            </button>
          </div>
        }
      />
      {alertMessage && <p role="alert" className="mb-4 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{alertMessage}</p>}

      {/* Filtros */}
      <div className="mb-4 flex flex-wrap gap-3 items-center border-b border-slate-100 pb-4">
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <Calendar size={14} className="text-slate-400" />
          <select
            value={String(period)}
            onChange={(e) => setPeriod(Number(e.target.value))}
            className="bg-transparent border-none text-sm text-slate-700 outline-none"
          >
            {PERIOD_OPTIONS.map((p) => (
              <option key={p.days} value={String(p.days)}>{p.label}</option>
            ))}
          </select>
        </div>
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <User size={14} className="text-slate-400" />
          <select
            value={agentId ? String(agentId) : ''}
            onChange={(e) => setAgentId(e.target.value ? Number(e.target.value) : null)}
            className="bg-transparent border-none text-sm text-slate-700 outline-none min-w-[120px]"
          >
            <option value="">Todos los agentes</option>
            {users.map((u) => (
              <option key={u.id} value={String(u.id)}>{u.fullName}</option>
            ))}
          </select>
        </div>
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2">
          <Filter size={14} className="text-slate-400" />
          <select
            value={channel}
            onChange={(e) => setChannel(e.target.value)}
            className="bg-transparent border-none text-sm text-slate-700 outline-none"
          >
            <option value="">Todos los canales</option>
            <option value="WHATSAPP">WhatsApp</option>
            <option value="EMAIL">Correo</option>
          </select>
        </div>
      </div>

      {/* KPIs */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4 mb-6">
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
          <p className="text-[10px] font-semibold text-slate-500 uppercase">Contactos activos</p>
          <p className="mt-1 text-2xl font-bold text-slate-800">{totalContacts}</p>
          <p className="mt-1 text-xs text-slate-500">{summary?.leads ?? 0} Leads · {summary?.customers ?? 0} Clientes</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
          <p className="text-[10px] font-semibold text-slate-500 uppercase">Mensajes enviados</p>
          <p className="mt-1 text-2xl font-bold text-slate-800">{summary?.messagesSent ?? 0}</p>
          <p className="mt-1 text-xs text-slate-500">WA: {summary?.messagesWhatsappSent ?? 0} · Correo: {summary?.messagesEmailSent ?? 0}</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
          <p className="text-[10px] font-semibold text-slate-500 uppercase">Tasa de respuesta</p>
          <p className="mt-1 text-2xl font-bold text-slate-800">{responseRatePct}%</p>
          <p className="mt-1 text-xs text-slate-500">outbound / inbound · Frente al periodo anterior</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
          <p className="text-[10px] font-semibold text-slate-500 uppercase">1ra respuesta promedio</p>
          <p className="mt-1 text-2xl font-bold text-slate-800">{Math.round(summary?.firstResponseMinutes ?? 0)} min</p>
          <p className="mt-1 text-xs text-slate-500">Dentro de SLA objetivo ({summary?.slaTargetMinutes ?? 20} min)</p>
        </div>
      </div>

      <div className="grid gap-5 xl:grid-cols-[1.5fr_1fr]">
        {/* Chart: Volumen de mensajes */}
        <section className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm flex flex-col">
          <div className="flex items-start justify-between mb-3">
            <div>
              <h2 className="text-sm font-bold">Volumen de mensajes por periodo</h2>
              <p className="mt-0.5 text-xs text-slate-400">{days} · Enviados y recibidos (WhatsApp vs Correo)</p>
            </div>
          </div>
          <div className="flex-1 relative overflow-x-auto" style={{ minHeight: 220 }}>
            <div className="flex items-end h-full gap-2 pb-4 min-w-[420px]">
              {chartDates.map((date) => {
                const d = chartData[date];
                const maxVal = Math.max(d.WAEnv, d.WARec, d.CorreoEnv, d.CorreoRec, 1);
                return (
                  <div key={date} className="flex flex-col items-center gap-1 flex-1 min-w-[44px]">
                    <div className="flex items-end gap-0.5 h-[160px] w-full justify-center">
                      <div className="w-3 sm:w-4 bg-blue-500/60 rounded-t" style={{ height: `${Math.max((d.WAEnv / maxVal) * 100, d.WAEnv ? 6 : 2)}%` }} title={`WA Env: ${d.WAEnv}`} />
                      <div className="w-3 sm:w-4 bg-blue-300 rounded-t" style={{ height: `${Math.max((d.WARec / maxVal) * 100, d.WARec ? 6 : 2)}%` }} title={`WA Rec: ${d.WARec}`} />
                      <div className="w-3 sm:w-4 bg-indigo-500/60 rounded-t" style={{ height: `${Math.max((d.CorreoEnv / maxVal) * 100, d.CorreoEnv ? 6 : 2)}%` }} title={`Correo Env: ${d.CorreoEnv}`} />
                      <div className="w-3 sm:w-4 bg-indigo-300 rounded-t" style={{ height: `${Math.max((d.CorreoRec / maxVal) * 100, d.CorreoRec ? 6 : 2)}%` }} title={`Correo Rec: ${d.CorreoRec}`} />
                    </div>
                    <span className="text-[10px] text-slate-400 whitespace-nowrap">{date}</span>
                  </div>
                );
              })}
            </div>
            <div className="flex flex-wrap gap-x-3 gap-y-1 mt-2 text-[10px]">
              <span className="flex items-center gap-1"><span className="w-3 h-3 rounded bg-blue-500/60" /> WA Env.</span>
              <span className="flex items-center gap-1"><span className="w-3 h-3 rounded bg-blue-300" /> WA Rec.</span>
              <span className="flex items-center gap-1"><span className="w-3 h-3 rounded bg-indigo-500/60" /> Correo Env.</span>
              <span className="flex items-center gap-1"><span className="w-3 h-3 rounded bg-indigo-300" /> Correo Rec.</span>
            </div>
          </div>
        </section>

        {/* Funnel */}
        <section className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm flex flex-col">
          <div className="flex items-start justify-between mb-3">
            <div>
              <h2 className="text-sm font-bold">Embudo por estado comercial</h2>
              <p className="mt-0.5 text-xs text-slate-400">Sincronizado en vivo con Contactos</p>
            </div>
            <div className="flex items-center gap-1 text-[10px] font-semibold text-emerald-700 bg-emerald-50 px-2 py-1 rounded">
              Conv. Lead → Cliente <span className="ml-1">{Math.round((summary?.conversionRate || 0) * 100)}%</span>
            </div>
          </div>
          <div className="flex-1 space-y-3">
            {funnel.map((stage) => {
              const pct = totalContacts > 0 ? (stage.count / totalContacts) * 100 : 0;
              return (
                <div key={stage.stageId}>
                  <div className="flex justify-between text-xs mb-1">
                    <span className="font-medium text-slate-600">{stage.name}</span>
                    <span className="text-slate-400">{stage.count} ({Math.round(pct)}%)</span>
                  </div>
                  <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                    <div className="h-full rounded-full bg-blue-500" style={{ width: `${Math.max(pct, 5)}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
          <div className="mt-3 flex items-center justify-between rounded-xl bg-slate-50 p-3">
            <div>
              <p className="text-[10px] text-slate-400">Clientes actuales</p>
              <p className="mt-0.5 text-sm font-bold">{summary?.customers ?? 0}</p>
            </div>
            <span className="flex items-center gap-1 text-[10px] font-semibold text-slate-500">
              <ArrowDownRight size={13} /> {summary?.overdueTasks ?? 0} vencidas
            </span>
          </div>
        </section>
      </div>

      {/* Tabla de agentes */}
      <section className="mt-5 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
        <div className="flex items-center justify-between mb-3">
          <h2 className="text-sm font-bold">Rendimiento por agente comercial</h2>
          <span className="text-[10px] text-slate-400">{days}</span>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-slate-100">
                <th className="px-4 py-3 text-left text-[10px] font-bold text-slate-500 uppercase">Comercial</th>
                <th className="px-4 py-3 text-left text-[10px] font-bold text-slate-500 uppercase">Contactos asignados</th>
                <th className="px-4 py-3 text-left text-[10px] font-bold text-slate-500 uppercase">Mensajes enviados</th>
                <th className="px-4 py-3 text-left text-[10px] font-bold text-slate-500 uppercase">Tasa de respuesta</th>
                <th className="px-4 py-3 text-left text-[10px] font-bold text-slate-500 uppercase">Tareas a tiempo</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {agents.map((agent) => (
                <tr key={agent.userId} className="hover:bg-slate-50">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <span className="flex h-8 w-8 items-center justify-center rounded-full bg-slate-200 text-xs font-bold text-slate-600">
                        {initials(agent.name)}
                      </span>
                      <div>
                        <p className="text-slate-800 font-medium">{agent.name}</p>
                        <p className="text-[10px] text-slate-400">{agent.role}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-slate-700">{agent.assignedContacts}</td>
                  <td className="px-4 py-3 text-slate-700">{agent.messagesSent}</td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <div className="h-2 w-20 overflow-hidden rounded-full bg-slate-100">
                        <div className="h-full rounded-full bg-green-500" style={{ width: `${Math.round(agent.responseRate * 100)}%` }} />
                      </div>
                      <span className="text-[10px] font-medium text-slate-600">{Math.round(agent.responseRate * 100)}%</span>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <div className="h-2 w-20 overflow-hidden rounded-full bg-slate-100">
                        <div className="h-full rounded-full bg-indigo-500" style={{ width: `${Math.round(agent.onTimeTasksRate * 100)}%` }} />
                      </div>
                      <span className="text-[10px] font-medium text-slate-600">{Math.round(agent.onTimeTasksRate * 100)}%</span>
                    </div>
                  </td>
                </tr>
              ))}
              {agents.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-4 py-8 text-center text-sm text-slate-400">Sin datos de agentes.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </>
  );
}

function initials(name: string) {
  return name.split(' ').map((p) => p[0]).slice(0, 2).join('');
}
