import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { tokenApi } from '../api';
import { errorMessage } from '../api/axios';
import { useAuth } from '../context/AuthContext';
import useSocket from '../services/useSocket';
import AlertMessage from '../components/AlertMessage';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';
import StatusBadge from '../components/StatusBadge';
import Toasts from '../components/Toasts';

const STEPS = ['WAITING', 'CALLED', 'SERVING', 'COMPLETED'];

function TokenCard({ token, onCancel, busy }) {
  const stepIndex = STEPS.indexOf(token.status);
  const ended = stepIndex === -1;
  return (
    <div className="sq-card overflow-hidden mb-4">
      <div className="token-display">
        <div className="small text-uppercase opacity-75">Your token</div>
        <div className="token-number">{token.tokenNumber}</div>
        <div className="mt-2">{token.serviceName} - {token.branchName}</div>
      </div>
      <div className="p-4">
        <div className="d-flex justify-content-center mb-3"><StatusBadge status={token.status} /></div>
        {!ended && (
          <div className="progress-steps">
            {STEPS.map((s, i) => (
              <div key={s} className={`progress-step ${i < stepIndex ? 'done' : ''} ${i === stepIndex ? 'current' : ''}`}>
                <div className="dot">{i + 1}</div>{s}
              </div>
            ))}
          </div>
        )}
        <div className="row text-center g-3 mt-2">
          {token.status === 'WAITING' && (
            <>
              <div className="col-4"><div className="fs-3 fw-bold">{token.position}</div><div className="small text-secondary">Your position</div></div>
              <div className="col-4"><div className="fs-3 fw-bold">{token.peopleAhead}</div><div className="small text-secondary">People ahead</div></div>
              <div className="col-4"><div className="fs-3 fw-bold">{token.estimatedWaitMinutes} min</div><div className="small text-secondary">Estimated wait</div></div>
            </>
          )}
          {(token.status === 'CALLED' || token.status === 'SERVING') && (
            <div className="col-12">
              <div className="alert alert-info mb-0">
                {token.status === 'CALLED' ? <>Your token is being called. Please go to <strong>{token.counterName}</strong>.</> : <>You are being served at <strong>{token.counterName}</strong>.</>}
              </div>
            </div>
          )}
          {ended && <div className="col-12 text-secondary">This token is {token.status.toLowerCase()}.</div>}
        </div>
        <hr />
        <div className="small text-secondary d-flex justify-content-between flex-wrap">
          <span>Now serving: <strong>{token.nowServing || 'none yet'}</strong></span>
          <span>Generated: {new Date(token.createdAt).toLocaleTimeString()}</span>
        </div>
        {(token.status === 'WAITING' || token.status === 'CALLED') && (
          <button className="btn btn-outline-danger mt-3" disabled={busy} onClick={() => onCancel(token.id)}>Cancel token</button>
        )}
      </div>
    </div>
  );
}

export default function MyToken() {
  const { id } = useParams();
  const { user } = useAuth();
  const [tokens, setTokens] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [toasts, setToasts] = useState([]);

  const load = useCallback(async () => {
    try {
      setTokens(id ? [await tokenApi.get(id)] : await tokenApi.myActive());
      setError('');
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => { setLoading(true); load(); }, [load]);
  // Fallback refresh in case a WebSocket message is missed.
  useEffect(() => { const t = setInterval(load, 30000); return () => clearInterval(t); }, [load]);

  // Subscribe to the queue of every token shown, plus personal notifications.
  const queueTopics = [...new Set(tokens.filter((t) => t.status === 'WAITING' || t.status === 'CALLED' || t.status === 'SERVING')
    .map((t) => `/topic/queue/${t.branchId}/${t.serviceId}`))];
  const connected = useSocket([
    ...queueTopics.map((destination) => ({ destination, handler: load })),
    {
      destination: `/topic/customer/${user.userId}`,
      handler: (msg) => { setToasts((x) => [...x, { id: Date.now() + Math.random(), message: msg.message }]); load(); },
    },
  ]);

  const cancel = async (tokenId) => {
    if (!window.confirm('Cancel this token?')) return;
    setBusy(true);
    try { await tokenApi.cancel(tokenId); await load(); } catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  };

  if (loading) return <Loader />;

  return (
    <div className="container py-4" style={{ maxWidth: 720 }}>
      <Toasts items={toasts} onDismiss={(tid) => setToasts((x) => x.filter((i) => i.id !== tid))} />
      <PageHeader title="My token" subtitle="Live queue tracking">
        <span className="small text-secondary"><span className={`live-dot ${connected ? 'on' : ''}`} />{connected ? 'Live updates on' : 'Reconnecting...'}</span>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      {tokens.length === 0 ? (
        <div className="sq-card p-4 text-center">
          <p className="mb-3">You do not have an active token.</p>
          <Link to="/customer/select-service" className="btn btn-primary">Get a token</Link>
        </div>
      ) : tokens.map((t) => <TokenCard key={t.id} token={t} onCancel={cancel} busy={busy} />)}
    </div>
  );
}
