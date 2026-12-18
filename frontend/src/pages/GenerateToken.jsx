import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { branchApi, queueApi, serviceApi, tokenApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';

export default function GenerateToken() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const branchId = params.get('branchId');
  const serviceId = params.get('serviceId');
  const [branch, setBranch] = useState(null);
  const [service, setService] = useState(null);
  const [queue, setQueue] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!branchId || !serviceId) { setLoading(false); return; }
    Promise.all([branchApi.list(), serviceApi.list(), queueApi.forService(serviceId, branchId)])
      .then(([b, s, q]) => {
        setBranch(b.find((x) => String(x.id) === branchId) || null);
        setService(s.find((x) => String(x.id) === serviceId) || null);
        setQueue(q);
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [branchId, serviceId]);

  const generate = async () => {
    setSubmitting(true);
    setError('');
    try {
      const token = await tokenApi.generate({ branchId: Number(branchId), serviceId: Number(serviceId) });
      navigate(`/customer/my-token/${token.id}`);
    } catch (e) {
      setError(errorMessage(e));
      setSubmitting(false);
    }
  };

  if (loading) return <Loader />;
  if (!branch || !service) {
    return (
      <div className="container py-4">
        <AlertMessage message={error || 'Please select a branch and a service first.'} />
        <Link to="/customer/select-service" className="btn btn-primary">Choose a service</Link>
      </div>
    );
  }

  const waiting = queue?.waitingCount ?? 0;
  return (
    <div className="container py-4" style={{ maxWidth: 640 }}>
      <PageHeader title="Confirm your token" subtitle="Review the details and generate your digital token" />
      <AlertMessage message={error} onClose={() => setError('')} />
      <div className="sq-card p-4">
        <dl className="row mb-0">
          <dt className="col-5">Branch</dt><dd className="col-7">{branch.name}, {branch.city}</dd>
          <dt className="col-5">Service</dt><dd className="col-7">{service.name} <span className="badge bg-primary">{service.code}</span></dd>
          <dt className="col-5">Customers waiting</dt><dd className="col-7">{waiting}</dd>
          <dt className="col-5">Now serving</dt>
          <dd className="col-7">{queue?.nowServing?.length ? queue.nowServing.map((n) => n.tokenNumber).join(', ') : 'No one yet'}</dd>
          <dt className="col-5">Estimated wait</dt><dd className="col-7">about {waiting * service.avgServiceMinutes} minutes (before counters are considered)</dd>
        </dl>
        <div className="d-flex gap-2 mt-4">
          <button className="btn btn-primary" onClick={generate} disabled={submitting}>
            {submitting ? 'Generating...' : 'Generate token'}
          </button>
          <Link to="/customer/select-service" className="btn btn-outline-secondary">Back</Link>
        </div>
      </div>
    </div>
  );
}
