import { useCallback, useEffect, useState } from 'react';
import { FaPen, FaTrash, FaPlus } from 'react-icons/fa6';
import { adminApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';

const EMPTY = { name: '', code: '', description: '', avgServiceMinutes: 5, active: true };

export default function ManageServices() {
  const [items, setItems] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [editId, setEditId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    try { setItems(await adminApi.services.list()); } catch (e) { setError(errorMessage(e)); }
  }, []);
  useEffect(() => { load(); }, [load]);

  const open = (item) => {
    setEditId(item ? item.id : null);
    setForm(item ? { name: item.name, code: item.code, description: item.description || '', avgServiceMinutes: item.avgServiceMinutes, active: item.active } : EMPTY);
    setShowForm(true); setError(''); setSuccess('');
  };

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    if (!form.name.trim()) return setError('Service name is required');
    if (!/^[A-Z]{2,4}$/.test(form.code)) return setError('Code must be 2-4 capital letters, for example CD');
    if (!(form.avgServiceMinutes >= 1 && form.avgServiceMinutes <= 120)) return setError('Average service time must be 1-120 minutes');
    setSaving(true);
    const body = { ...form, avgServiceMinutes: Number(form.avgServiceMinutes) };
    try {
      if (editId) await adminApi.services.update(editId, body); else await adminApi.services.create(body);
      setSuccess(editId ? 'Service updated' : 'Service created');
      setShowForm(false);
      await load();
    } catch (err) { setError(errorMessage(err)); } finally { setSaving(false); }
  };

  const remove = async (item) => {
    if (!window.confirm(`Delete "${item.name}"?`)) return;
    setError(''); setSuccess('');
    try { const r = await adminApi.services.remove(item.id); setSuccess(r.message); await load(); } catch (err) { setError(errorMessage(err)); }
  };

  return (
    <DashboardLayout>
      <PageHeader title="Banking services" subtitle="Each service has its own queue and token prefix">
        <button className="btn btn-primary" onClick={() => open(null)}><FaPlus className="me-1" />Add service</button>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      <AlertMessage type="success" message={success} onClose={() => setSuccess('')} />

      {showForm && (
        <form className="sq-card p-3 mb-4" onSubmit={submit} noValidate>
          <h5>{editId ? 'Edit service' : 'New service'}</h5>
          <div className="row g-3">
            <div className="col-md-4"><label className="form-label">Name</label>
              <input className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
            <div className="col-md-2"><label className="form-label">Token prefix</label>
              <input className="form-control" maxLength={4} value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} /></div>
            <div className="col-md-3"><label className="form-label">Avg. minutes</label>
              <input type="number" min="1" max="120" className="form-control" value={form.avgServiceMinutes} onChange={(e) => setForm({ ...form, avgServiceMinutes: e.target.value })} /></div>
            <div className="col-md-3 d-flex align-items-end"><div className="form-check form-switch">
              <input className="form-check-input" type="checkbox" id="svc-active" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} />
              <label className="form-check-label" htmlFor="svc-active">Active</label></div></div>
            <div className="col-12"><label className="form-label">Description</label>
              <input className="form-control" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
          </div>
          <div className="mt-3 d-flex gap-2">
            <button className="btn btn-primary" disabled={saving}>{saving ? 'Saving...' : 'Save'}</button>
            <button type="button" className="btn btn-outline-secondary" onClick={() => setShowForm(false)}>Cancel</button>
          </div>
        </form>
      )}

      {items === null ? <Loader /> : (
        <div className="sq-card table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead><tr><th>Name</th><th>Prefix</th><th>Avg. time</th><th>Description</th><th>Status</th><th /></tr></thead>
            <tbody>
              {items.map((s) => (
                <tr key={s.id}>
                  <td className="fw-semibold">{s.name}</td><td><span className="badge bg-primary">{s.code}</span></td>
                  <td>{s.avgServiceMinutes} min</td><td className="text-secondary">{s.description}</td>
                  <td><span className={`badge bg-${s.active ? 'success' : 'secondary'}`}>{s.active ? 'Active' : 'Inactive'}</span></td>
                  <td className="text-end text-nowrap">
                    <button className="btn btn-sm btn-outline-primary me-1" onClick={() => open(s)} aria-label="Edit"><FaPen /></button>
                    <button className="btn btn-sm btn-outline-danger" onClick={() => remove(s)} aria-label="Delete"><FaTrash /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </DashboardLayout>
  );
}
