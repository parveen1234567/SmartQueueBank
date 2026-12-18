import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { branchApi, queueApi, serviceApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';

export default function SelectService() {
  const navigate = useNavigate();
  const [branches, setBranches] = useState([]);
  const [services, setServices] = useState([]);
  const [branchId, setBranchId] = useState('');
  const [queues, setQueues] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([branchApi.list(), serviceApi.list()])
      .then(([b, s]) => {
        setBranches(b); setServices(s);
        if (b.length) setBranchId(String(b[0].id));
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!branchId) return;
    queueApi.forBranch(branchId)
      .then((list) => setQueues(Object.fromEntries(list.map((q) => [q.serviceId, q]))))
      .catch((e) => setError(errorMessage(e)));
  }, [branchId]);

  if (loading) return <Loader />;

  return (
    <div className="container py-4">
      <PageHeader title="Select a service" subtitle="Choose your branch, then the service you need" />
      <AlertMessage message={error} onClose={() => setError('')} />
      <div className="sq-card p-3 mb-4">
        <label className="form-label fw-semibold" htmlFor="branch">Bank branch</label>
        <select id="branch" className="form-select" value={branchId} onChange={(e) => setBranchId(e.target.value)}>
          {branches.map((b) => <option key={b.id} value={b.id}>{b.name} - {b.city}</option>)}
        </select>
        {branches.length === 0 && <div className="text-secondary mt-2">No active branches are available.</div>}
      </div>

      <div className="row g-3">
        {services.map((s) => {
          const q = queues[s.id];
          return (
            <div className="col-sm-6 col-lg-4" key={s.id}>
              <div className="sq-card service-tile p-3 h-100" role="button" tabIndex={0}
                onClick={() => branchId && navigate(`/customer/generate?branchId=${branchId}&serviceId=${s.id}`)}
                onKeyDown={(e) => e.key === 'Enter' && branchId && navigate(`/customer/generate?branchId=${branchId}&serviceId=${s.id}`)}>
                <div className="d-flex justify-content-between align-items-start">
                  <h5 className="mb-1">{s.name}</h5>
                  <span className="badge bg-primary">{s.code}</span>
                </div>
                <div className="text-secondary small mb-3">{s.description}</div>
                <div className="d-flex justify-content-between small">
                  <span>Waiting now: <strong>{q ? q.waitingCount : '-'}</strong></span>
                  <span>~{s.avgServiceMinutes} min each</span>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
