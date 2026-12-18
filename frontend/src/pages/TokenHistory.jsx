import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { tokenApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';
import StatusBadge from '../components/StatusBadge';

export default function TokenHistory() {
  const [tokens, setTokens] = useState([]);
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const load = useCallback(async () => {
    try { setTokens(await tokenApi.my()); } catch (e) { setError(errorMessage(e)); } finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);

  const cancel = async (id) => {
    if (!window.confirm('Cancel this token?')) return;
    setError(''); setSuccess('');
    try { await tokenApi.cancel(id); setSuccess('Token cancelled'); await load(); } catch (e) { setError(errorMessage(e)); }
  };

  if (loading) return <Loader />;
  const shown = filter === 'ALL' ? tokens : tokens.filter((t) => t.status === filter);

  return (
    <div className="container py-4">
      <PageHeader title="Token history" subtitle="All tokens you have generated">
        <select className="form-select" style={{ width: 170 }} value={filter} onChange={(e) => setFilter(e.target.value)} aria-label="Filter by status">
          {['ALL', 'WAITING', 'CALLED', 'SERVING', 'COMPLETED', 'CANCELLED', 'SKIPPED'].map((s) => <option key={s}>{s}</option>)}
        </select>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      <AlertMessage type="success" message={success} onClose={() => setSuccess('')} />
      <div className="sq-card table-responsive">
        <table className="table table-hover align-middle mb-0">
          <thead><tr><th>Date</th><th>Token</th><th>Service</th><th>Branch</th><th>Counter</th><th>Status</th><th>Created</th><th /></tr></thead>
          <tbody>
            {shown.length === 0 && <tr><td colSpan="8" className="text-center text-secondary py-4">No tokens found.</td></tr>}
            {shown.map((t) => (
              <tr key={t.id}>
                <td>{t.businessDate}</td>
                <td className="fw-semibold">{t.tokenNumber}</td>
                <td>{t.serviceName}</td>
                <td>{t.branchName}</td>
                <td>{t.counterName || '-'}</td>
                <td><StatusBadge status={t.status} /></td>
                <td>{new Date(t.createdAt).toLocaleTimeString()}</td>
                <td className="text-end text-nowrap">
                  {['WAITING', 'CALLED', 'SERVING'].includes(t.status) && <Link to={`/customer/my-token/${t.id}`} className="btn btn-sm btn-outline-primary me-1">Track</Link>}
                  {['WAITING', 'CALLED'].includes(t.status) && <button className="btn btn-sm btn-outline-danger" onClick={() => cancel(t.id)}>Cancel</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
