import { useCallback, useEffect, useState } from 'react';
import { FaTicket, FaHourglassHalf, FaCircleCheck, FaBan, FaUsers, FaDesktop } from 'react-icons/fa6';
import { adminApi, serviceApi } from '../api';
import { errorMessage } from '../api/axios';
import useSocket from '../services/useSocket';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';
import StatCard from '../components/StatCard';
import StatusBadge from '../components/StatusBadge';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [queues, setQueues] = useState([]);
  const [tokens, setTokens] = useState([]);
  const [branches, setBranches] = useState([]);
  const [services, setServices] = useState([]);
  const [filters, setFilters] = useState({ status: '', serviceId: '', date: '' });
  const [error, setError] = useState('');

  const loadTokens = useCallback(async () => {
    const params = {};
    if (filters.status) params.status = filters.status;
    if (filters.serviceId) params.serviceId = filters.serviceId;
    if (filters.date) params.date = filters.date;
    setTokens(await adminApi.tokens(params));
  }, [filters]);

  const loadAll = useCallback(async () => {
    try {
      const [a, q] = await Promise.all([adminApi.analytics(7), adminApi.queues()]);
      setStats(a); setQueues(q);
      await loadTokens();
      setError('');
    } catch (e) { setError(errorMessage(e)); }
  }, [loadTokens]);

  useEffect(() => {
    adminApi.branches.list().then(setBranches).catch(() => {});
    serviceApi.list().then(setServices).catch(() => {});
  }, []);
  useEffect(() => { loadAll(); }, [loadAll]);

  const connected = useSocket(branches.map((b) => ({ destination: `/topic/staff/${b.id}`, handler: loadAll })));

  if (!stats) return <DashboardLayout>{error ? <AlertMessage message={error} /> : <Loader />}</DashboardLayout>;

  return (
    <DashboardLayout>
      <PageHeader title="Branch dashboard" subtitle="Live overview of today's queues">
        <span className="small text-secondary"><span className={`live-dot ${connected ? 'on' : ''}`} />{connected ? 'Live' : 'Offline'}</span>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />

      <div className="row g-3 mb-4">
        <div className="col-6 col-xl-2"><StatCard title="Generated today" value={stats.totalToday} icon={<FaTicket />} /></div>
        <div className="col-6 col-xl-2"><StatCard title="Waiting now" value={stats.waitingNow} icon={<FaHourglassHalf />} color="#fd7e14" /></div>
        <div className="col-6 col-xl-2"><StatCard title="Completed" value={stats.completedToday} icon={<FaCircleCheck />} color="#198754" /></div>
        <div className="col-6 col-xl-2"><StatCard title="Cancelled / skipped" value={`${stats.cancelledToday} / ${stats.skippedToday}`} icon={<FaBan />} color="#dc3545" /></div>
        <div className="col-6 col-xl-2"><StatCard title="Active counters" value={stats.activeCounters} icon={<FaDesktop />} color="#6f42c1" /></div>
        <div className="col-6 col-xl-2"><StatCard title="Customers" value={stats.totalCustomers} icon={<FaUsers />} color="#0dcaf0" /></div>
      </div>

      <h5 className="mb-3">Queue monitor</h5>
      <div className="row g-3 mb-4">
        {queues.map((q) => (
          <div className="col-md-6 col-xl-4" key={`${q.branchId}-${q.serviceId}`}>
            <div className="sq-card p-3 h-100">
              <div className="d-flex justify-content-between">
                <strong>{q.serviceName}</strong><span className="badge bg-primary">{q.serviceCode}</span>
              </div>
              <div className="small text-secondary">{q.branchName}</div>
              <div className="mt-2">Waiting: <strong>{q.waitingCount}</strong></div>
              <div className="small">Now serving: {q.nowServing.length ? q.nowServing.map((n) => `${n.tokenNumber}${n.counterName ? ` @ ${n.counterName}` : ''}`).join(', ') : 'none'}</div>
              <div className="small text-secondary">Next: {q.nextTokens.slice(0, 5).join(', ') || '-'}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="sq-card">
        <div className="p-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
          <h5 className="mb-0">Tokens</h5>
          <div className="d-flex flex-wrap gap-2">
            <input type="date" className="form-control" style={{ width: 160 }} value={filters.date} onChange={(e) => setFilters({ ...filters, date: e.target.value })} aria-label="Date" />
            <select className="form-select" style={{ width: 150 }} value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })} aria-label="Status">
              <option value="">All statuses</option>
              {['WAITING', 'CALLED', 'SERVING', 'COMPLETED', 'CANCELLED', 'SKIPPED'].map((s) => <option key={s}>{s}</option>)}
            </select>
            <select className="form-select" style={{ width: 200 }} value={filters.serviceId} onChange={(e) => setFilters({ ...filters, serviceId: e.target.value })} aria-label="Service">
              <option value="">All services</option>
              {services.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
        </div>
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead><tr><th>Token</th><th>Service</th><th>Branch</th><th>Customer</th><th>Counter</th><th>Status</th><th>Created</th><th>Completed</th></tr></thead>
            <tbody>
              {tokens.length === 0 && <tr><td colSpan="8" className="text-center text-secondary py-4">No tokens for this selection.</td></tr>}
              {tokens.map((t) => (
                <tr key={t.id}>
                  <td className="fw-semibold">{t.tokenNumber}</td><td>{t.serviceName}</td><td>{t.branchName}</td><td>{t.customerName}</td>
                  <td>{t.counterName || '-'}</td><td><StatusBadge status={t.status} /></td>
                  <td>{new Date(t.createdAt).toLocaleTimeString()}</td>
                  <td>{t.completedAt ? new Date(t.completedAt).toLocaleTimeString() : '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </DashboardLayout>
  );
}
