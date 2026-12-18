import { useCallback, useEffect, useState } from 'react';
import { FaForwardStep, FaPlay, FaCheck, FaUserSlash } from 'react-icons/fa6';
import { serviceApi, staffApi } from '../api';
import { errorMessage } from '../api/axios';
import useSocket from '../services/useSocket';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';
import StatCard from '../components/StatCard';
import StatusBadge from '../components/StatusBadge';

export default function StaffDashboard() {
  const [data, setData] = useState(null);
  const [services, setServices] = useState([]);
  const [serviceId, setServiceId] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try { setData(await staffApi.queue()); } catch (e) { setError(errorMessage(e)); }
  }, []);

  useEffect(() => { load(); serviceApi.list().then(setServices).catch(() => {}); }, [load]);

  const connected = useSocket(data?.branchId ? [{ destination: `/topic/staff/${data.branchId}`, handler: load }] : []);

  const act = async (fn, okMessage) => {
    setBusy(true); setError(''); setSuccess('');
    try {
      const result = await fn();
      if (okMessage) setSuccess(okMessage(result));
      await load();
    } catch (e) {
      setError(errorMessage(e));
      await load();
    } finally { setBusy(false); }
  };

  if (!data) return <DashboardLayout>{error ? <AlertMessage message={error} /> : <Loader />}</DashboardLayout>;

  const current = data.current;
  return (
    <DashboardLayout>
      <PageHeader title="Counter queue" subtitle={`${data.staffName} (${data.employeeCode}) - ${data.branchName}`}>
        <span className="small text-secondary"><span className={`live-dot ${connected ? 'on' : ''}`} />{connected ? 'Live' : 'Offline'}</span>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      <AlertMessage type="success" message={success} onClose={() => setSuccess('')} />

      {!data.counterId ? (
        <AlertMessage type="warning" message="You are not assigned to a counter yet. Please ask the branch manager to assign one." />
      ) : (
        <>
          <div className="row g-3 mb-4">
            <div className="col-md-4"><StatCard title={`Assigned counter${data.counterServiceName ? ` (${data.counterServiceName})` : ' (all services)'}`} value={data.counterName} icon={<FaCheck />} /></div>
            <div className="col-md-4"><StatCard title="Customers waiting" value={data.waitingCount} icon={<FaForwardStep />} color="#fd7e14" /></div>
            <div className="col-md-4"><StatCard title="Served today / skipped" value={`${data.servedToday} / ${data.skippedToday}`} icon={<FaCheck />} color="#198754" /></div>
          </div>

          <div className="sq-card p-3 mb-4">
            <h5>Current customer</h5>
            {current ? (
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-3">
                <div>
                  <div className="fs-2 fw-bold">{current.tokenNumber} <StatusBadge status={current.status} /></div>
                  <div className="text-secondary">{current.serviceName} - {current.customerName}</div>
                </div>
                <div className="d-flex gap-2">
                  {current.status === 'CALLED' && (
                    <>
                      <button className="btn btn-primary" disabled={busy} onClick={() => act(() => staffApi.start(current.id), (t) => `Serving ${t.tokenNumber}`)}><FaPlay className="me-1" />Start serving</button>
                      <button className="btn btn-outline-danger" disabled={busy} onClick={() => act(() => staffApi.skip(current.id), (t) => `${t.tokenNumber} skipped`)}><FaUserSlash className="me-1" />Skip (absent)</button>
                    </>
                  )}
                  {current.status === 'SERVING' && (
                    <button className="btn btn-success" disabled={busy} onClick={() => act(() => staffApi.complete(current.id), (t) => `${t.tokenNumber} completed`)}><FaCheck className="me-1" />Complete service</button>
                  )}
                </div>
              </div>
            ) : (
              <div className="d-flex flex-wrap align-items-center gap-3">
                <span className="text-secondary">No customer at your counter.</span>
                {!data.counterServiceId && (
                  <select className="form-select" style={{ width: 230 }} value={serviceId} onChange={(e) => setServiceId(e.target.value)} aria-label="Service queue">
                    <option value="">Any service (first come first served)</option>
                    {services.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                  </select>
                )}
                <button className="btn btn-primary" disabled={busy || data.waitingCount === 0}
                  onClick={() => act(() => staffApi.callNext(serviceId ? Number(serviceId) : null), (t) => `Called ${t.tokenNumber}`)}>
                  <FaForwardStep className="me-1" />Call next
                </button>
              </div>
            )}
          </div>

          <div className="sq-card table-responsive">
            <div className="p-3 pb-0"><h5>Waiting customers</h5></div>
            <table className="table table-hover align-middle mb-0">
              <thead><tr><th>Token</th><th>Service</th><th>Customer</th><th>Waiting since</th><th>Status</th></tr></thead>
              <tbody>
                {data.waiting.length === 0 && <tr><td colSpan="5" className="text-center text-secondary py-4">The queue is empty.</td></tr>}
                {data.waiting.map((t) => (
                  <tr key={t.id}>
                    <td className="fw-semibold">{t.tokenNumber}</td><td>{t.serviceName}</td><td>{t.customerName}</td>
                    <td>{new Date(t.createdAt).toLocaleTimeString()}</td><td><StatusBadge status={t.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
