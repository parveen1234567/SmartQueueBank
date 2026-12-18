import { useCallback, useEffect, useState } from 'react';
import { FaPen, FaUserSlash, FaPlus } from 'react-icons/fa6';
import { adminApi } from '../api';
import { errorMessage } from '../api/axios';
import AlertMessage from '../components/AlertMessage';
import DashboardLayout from '../components/DashboardLayout';
import Loader from '../components/Loader';
import PageHeader from '../components/PageHeader';

const EMPTY = { fullName: '', email: '', password: '', phone: '', employeeCode: '', branchId: '', counterId: '', active: true };

export default function ManageStaff() {
  const [items, setItems] = useState(null);
  const [branches, setBranches] = useState([]);
  const [counters, setCounters] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editId, setEditId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    try {
      const [s, b, c] = await Promise.all([adminApi.staff.list(), adminApi.branches.list(), adminApi.counters.list()]);
      setItems(s); setBranches(b); setCounters(c);
    } catch (e) { setError(errorMessage(e)); }
  }, []);
  useEffect(() => { load(); }, [load]);

  const open = (item) => {
    setEditId(item ? item.id : null);
    setForm(item
      ? { fullName: item.fullName, email: item.email, password: '', phone: item.phone || '', employeeCode: item.employeeCode,
          branchId: String(item.branchId), counterId: item.counterId ? String(item.counterId) : '', active: item.active }
      : { ...EMPTY, branchId: branches[0] ? String(branches[0].id) : '' });
    setShowForm(true); setError(''); setSuccess('');
  };

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    if (!form.fullName.trim()) return setError('Full name is required');
    if (!/^\S+@\S+\.\S+$/.test(form.email)) return setError('Enter a valid email address');
    if (!editId && !form.password) return setError('Password is required for new staff');
    if (form.password && !/^(?=.*[A-Za-z])(?=.*\d).{8,64}$/.test(form.password)) return setError('Password needs 8+ characters with a letter and a digit');
    if (!form.employeeCode.trim()) return setError('Employee code is required');
    if (!form.branchId) return setError('Select a branch');
    setSaving(true);
    const body = {
      fullName: form.fullName.trim(), email: form.email.trim(), password: form.password, phone: form.phone.trim(),
      employeeCode: form.employeeCode.trim(), branchId: Number(form.branchId),
      counterId: form.counterId ? Number(form.counterId) : null, active: form.active,
    };
    try {
      if (editId) await adminApi.staff.update(editId, body); else await adminApi.staff.create(body);
      setSuccess(editId ? 'Staff member updated' : 'Staff member registered');
      setShowForm(false);
      await load();
    } catch (err) { setError(errorMessage(err)); } finally { setSaving(false); }
  };

  const assign = async (staff, counterId) => {
    setError(''); setSuccess('');
    try { await adminApi.staff.assignCounter(staff.id, counterId ? Number(counterId) : null); setSuccess('Counter assignment saved'); await load(); }
    catch (err) { setError(errorMessage(err)); await load(); }
  };

  const deactivate = async (staff) => {
    if (!window.confirm(`Deactivate ${staff.fullName}?`)) return;
    setError(''); setSuccess('');
    try { const r = await adminApi.staff.deactivate(staff.id); setSuccess(r.message); await load(); } catch (err) { setError(errorMessage(err)); }
  };

  const countersOf = (branchId) => counters.filter((c) => String(c.branchId) === String(branchId) && c.active);

  return (
    <DashboardLayout>
      <PageHeader title="Staff" subtitle="Register staff and assign them to counters">
        <button className="btn btn-primary" onClick={() => open(null)}><FaPlus className="me-1" />Register staff</button>
      </PageHeader>
      <AlertMessage message={error} onClose={() => setError('')} />
      <AlertMessage type="success" message={success} onClose={() => setSuccess('')} />

      {showForm && (
        <form className="sq-card p-3 mb-4" onSubmit={submit} noValidate>
          <h5>{editId ? 'Edit staff member' : 'Register staff member'}</h5>
          <div className="row g-3">
            <div className="col-md-4"><label className="form-label">Full name</label>
              <input className="form-control" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></div>
            <div className="col-md-4"><label className="form-label">Email</label>
              <input type="email" className="form-control" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></div>
            <div className="col-md-4"><label className="form-label">{editId ? 'New password (optional)' : 'Password'}</label>
              <input type="password" className="form-control" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} autoComplete="new-password" /></div>
            <div className="col-md-3"><label className="form-label">Phone</label>
              <input className="form-control" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
            <div className="col-md-3"><label className="form-label">Employee code</label>
              <input className="form-control" value={form.employeeCode} onChange={(e) => setForm({ ...form, employeeCode: e.target.value })} /></div>
            <div className="col-md-3"><label className="form-label">Branch</label>
              <select className="form-select" value={form.branchId} onChange={(e) => setForm({ ...form, branchId: e.target.value, counterId: '' })}>
                <option value="">Select...</option>
                {branches.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}
              </select></div>
            <div className="col-md-3"><label className="form-label">Counter</label>
              <select className="form-select" value={form.counterId} onChange={(e) => setForm({ ...form, counterId: e.target.value })}>
                <option value="">Unassigned</option>
                {countersOf(form.branchId).map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select></div>
            <div className="col-12"><div className="form-check form-switch">
              <input className="form-check-input" type="checkbox" id="stf-active" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} />
              <label className="form-check-label" htmlFor="stf-active">Active account</label></div></div>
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
            <thead><tr><th>Name</th><th>Email</th><th>Code</th><th>Branch</th><th>Counter</th><th>Status</th><th /></tr></thead>
            <tbody>
              {items.length === 0 && <tr><td colSpan="7" className="text-center text-secondary py-4">No staff registered.</td></tr>}
              {items.map((s) => (
                <tr key={s.id}>
                  <td className="fw-semibold">{s.fullName}</td><td>{s.email}</td><td>{s.employeeCode}</td><td>{s.branchName}</td>
                  <td>
                    <select className="form-select form-select-sm" style={{ minWidth: 130 }} value={s.counterId || ''} disabled={!s.active}
                      onChange={(e) => assign(s, e.target.value)} aria-label={`Counter for ${s.fullName}`}>
                      <option value="">Unassigned</option>
                      {countersOf(s.branchId).map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                    </select>
                  </td>
                  <td><span className={`badge bg-${s.active ? 'success' : 'secondary'}`}>{s.active ? 'Active' : 'Inactive'}</span></td>
                  <td className="text-end text-nowrap">
                    <button className="btn btn-sm btn-outline-primary me-1" onClick={() => open(s)} aria-label="Edit"><FaPen /></button>
                    {s.active && <button className="btn btn-sm btn-outline-danger" onClick={() => deactivate(s)} aria-label="Deactivate"><FaUserSlash /></button>}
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
