import { useCallback, useEffect, useState } from 'react';
import { FaDownload } from 'react-icons/fa6';
import { Bar, BarChart, CartesianGrid, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { adminApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';
import StatCard from '../components/StatCard';

const COLORS = ['#0b5ed7', '#198754', '#fd7e14', '#6f42c1', '#dc3545', '#0dcaf0', '#6c757d'];
const STATUS_COLORS = { WAITING: '#ffc107', CALLED: '#0dcaf0', SERVING: '#0b5ed7', COMPLETED: '#198754', CANCELLED: '#6c757d', SKIPPED: '#dc3545' };

function ChartCard({ title, children }) {
  return (
    <div className="sq-card p-3 h-100">
      <h6 className="mb-3">{title}</h6>
      <div style={{ width: '100%', height: 280 }}>{children}</div>
    </div>
  );
}

export default function Analytics() {
  const [days, setDays] = useState(7);
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try { setData(await adminApi.analytics(days)); setError(''); } catch (e) { setError(errorMessage(e)); }
  }, [days]);
  useEffect(() => { setData(null); load(); }, [load]);

  const exportCsv = () => {
    const rows = [['Date', 'Generated', 'Completed', 'Cancelled'], ...data.dailyTrend.map((d) => [d.date, d.generated, d.completed, d.cancelled])];
    rows.push([], ['Service (today)', 'Tokens'], ...data.byService.map((s) => [s.name, s.count]));
    rows.push([], ['Counter (period)', 'Completed'], ...data.counterPerformance.map((c) => [c.counterName, c.served]));
    const csv = rows.map((r) => r.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(',')).join('\n');
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv' }));
    const a = document.createElement('a');
    a.href = url; a.download = `smart-queue-report-${new Date().toISOString().slice(0, 10)}.csv`; a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <DashboardLayout>
      <PageHeader title="Analytics & reports" subtitle="Statistics generated from the token database">
        <select className="form-select" style={{ width: 150 }} value={days} onChange={(e) => setDays(Number(e.target.value))} aria-label="Period">
          <option value={7}>Last 7 days</option><option value={14}>Last 14 days</option><option value={30}>Last 30 days</option>
        </select>
        <button className="btn btn-outline-primary" onClick={exportCsv} disabled={!data}><FaDownload className="me-1" />Export CSV</button>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      {!data ? <Loader /> : (
        <>
          <div className="row g-3 mb-4">
            <div className="col-6 col-lg-3"><StatCard title="Tokens today" value={data.totalToday} icon="#" /></div>
            <div className="col-6 col-lg-3"><StatCard title="Completed today" value={data.completedToday} icon="✓" color="#198754" /></div>
            <div className="col-6 col-lg-3"><StatCard title="Avg. wait (min)" value={data.avgWaitMinutes} icon="⏱" color="#fd7e14" /></div>
            <div className="col-6 col-lg-3"><StatCard title="Avg. service (min)" value={data.avgServiceMinutes} icon="⚙" color="#6f42c1" /></div>
          </div>
          <div className="row g-3">
            <div className="col-lg-8">
              <ChartCard title="Daily tokens">
                <ResponsiveContainer>
                  <LineChart data={data.dailyTrend}>
                    <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="date" /><YAxis allowDecimals={false} /><Tooltip /><Legend />
                    <Line type="monotone" dataKey="generated" stroke="#0b5ed7" strokeWidth={2} name="Generated" />
                    <Line type="monotone" dataKey="completed" stroke="#198754" strokeWidth={2} name="Completed" />
                    <Line type="monotone" dataKey="cancelled" stroke="#6c757d" strokeWidth={2} name="Cancelled" />
                  </LineChart>
                </ResponsiveContainer>
              </ChartCard>
            </div>
            <div className="col-lg-4">
              <ChartCard title="Today by status">
                <ResponsiveContainer>
                  <PieChart>
                    <Pie data={data.byStatus.filter((s) => s.count > 0)} dataKey="count" nameKey="status" outerRadius={90} label>
                      {data.byStatus.filter((s) => s.count > 0).map((s) => <Cell key={s.status} fill={STATUS_COLORS[s.status]} />)}
                    </Pie>
                    <Tooltip /><Legend />
                  </PieChart>
                </ResponsiveContainer>
              </ChartCard>
            </div>
            <div className="col-lg-6">
              <ChartCard title="Today by service">
                <ResponsiveContainer>
                  <BarChart data={data.byService}>
                    <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" interval={0} tick={{ fontSize: 11 }} /><YAxis allowDecimals={false} /><Tooltip />
                    <Bar dataKey="count" name="Tokens">{data.byService.map((s, i) => <Cell key={s.name} fill={COLORS[i % COLORS.length]} />)}</Bar>
                  </BarChart>
                </ResponsiveContainer>
              </ChartCard>
            </div>
            <div className="col-lg-6">
              <ChartCard title="Tokens by hour (today)">
                <ResponsiveContainer>
                  <BarChart data={data.hourly}>
                    <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="hour" /><YAxis allowDecimals={false} /><Tooltip />
                    <Bar dataKey="count" fill="#0b5ed7" name="Tokens" />
                  </BarChart>
                </ResponsiveContainer>
              </ChartCard>
            </div>
            <div className="col-12">
              <ChartCard title={`Completed services per counter (last ${days} days)`}>
                <ResponsiveContainer>
                  <BarChart data={data.counterPerformance}>
                    <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="counterName" /><YAxis allowDecimals={false} /><Tooltip />
                    <Bar dataKey="served" fill="#198754" name="Completed" />
                  </BarChart>
                </ResponsiveContainer>
              </ChartCard>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
