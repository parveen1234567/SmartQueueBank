import { useCallback, useEffect, useState } from 'react';
import { FaPen, FaTrash, FaPlus } from 'react-icons/fa6';
import { adminApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';

const EMPTY = { branchId: '', name: '', serviceId: '', active: true };

export default function ManageCounters() {
  const [items, setItems] = useState(null);
  const [branches, setBranches] = useState([]);
  const [services, setServices] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editId, setEditId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    try {
      const [c, b, s] = await Promise.all([adminApi.counters.list(), adminApi.branches.list(), adminApi.services.list()]);
      setItems(c); setBranches(b); setServices(s);
    } catch (e) { setError(errorMessage(e)); }
  }, []);
  useEffect(() => { load(); }, [load]);

  const open = (item) => {
    setEditId(item ? item.id : null);
    setForm(item
      ? { branchId: String(item.branchId), name: item.name, serviceId: item.serviceId ? String(item.serviceId) : '', active: item.active }
      : { ...EMPTY, branchId: branches[0] ? String(branches[0].id) : '' });
    setShowForm(true); setError(''); setSuccess('');
  };

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    if (!form.branchId) return setError('Select a branch');
    if (!form.name.trim()) return setError('Counter name is required');
    setSaving(true);
    const body = { branchId: Number(form.branchId), name: form.name.trim(), serviceId: form.serviceId ? Number(form.serviceId) : null, active: form.active };
    try {
      if (editId) await adminApi.counters.update(editId, body); else await adminApi.counters.create(body);
      setSuccess(editId ? 'Counter updated' : 'Counter created');
      setShowForm(false);
      await load();
    } catch (err) { setError(errorMessage(err)); } finally { setSaving(false); }
  };

  const remove = async (item) => {
    if (!window.confirm(`Delete "${item.name}"?`)) return;
    setError(''); setSuccess('');
    try { const r = await adminApi.counters.remove(item.id); setSuccess(r.message); await load(); } catch (err) { setError(errorMessage(err)); }
  };

  return (
    <DashboardLayout>
      <PageHeader title="Counters" subtitle="Service windows in each branch">
        <button className="btn btn-primary" onClick={() => open(null)}><FaPlus className="me-1" />Add counter</button>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      <AlertMessage type="success" message={success} onClose={() => setSuccess('')} />

      {showForm && (
        <form className="sq-card p-3 mb-4" onSubmit={submit} noValidate>
          <h5>{editId ? 'Edit counter' : 'New counter'}</h5>
          <div className="row g-3">
            <div className="col-md-3"><label className="form-label">Branch</label>
              <select className="form-select" value={form.branchId} disabled={!!editId} onChange={(e) => setForm({ ...form, branchId: e.target.value })}>
                <option value="">Select...</option>
                {branches.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}
              </select></div>
            <div className="col-md-3"><label className="form-label">Counter name</label>
              <input className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
            <div className="col-md-4"><label className="form-label">Dedicated service</label>
              <select className="form-select" value={form.serviceId} onChange={(e) => setForm({ ...form, serviceId: e.target.value })}>
                <option value="">All services</option>
                {services.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select></div>
            <div className="col-md-2 d-flex align-items-end"><div className="form-check form-switch">
              <input className="form-check-input" type="checkbox" id="ctr-active" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} />
              <label className="form-check-label" htmlFor="ctr-active">Active</label></div></div>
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
            <thead><tr><th>Branch</th><th>Counter</th><th>Service</th><th>Assigned staff</th><th>Status</th><th /></tr></thead>
            <tbody>
              {items.length === 0 && <tr><td colSpan="6" className="text-center text-secondary py-4">No counters yet.</td></tr>}
              {items.map((c) => (
                <tr key={c.id}>
                  <td>{c.branchName}</td><td className="fw-semibold">{c.name}</td><td>{c.serviceName || 'All services'}</td>
                  <td>{c.staffName || <span className="text-secondary">Unassigned</span>}</td>
                  <td><span className={`badge bg-${c.active ? 'success' : 'secondary'}`}>{c.active ? 'Active' : 'Inactive'}</span></td>
                  <td className="text-end text-nowrap">
                    <button className="btn btn-sm btn-outline-primary me-1" onClick={() => open(c)} aria-label="Edit"><FaPen /></button>
                    <button className="btn btn-sm btn-outline-danger" onClick={() => remove(c)} aria-label="Delete"><FaTrash /></button>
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
