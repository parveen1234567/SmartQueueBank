
import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { errorMessage } from '../api/axios';
import { homePathFor, useAuth } from '../context/AuthContext';
import AlertMessage from '../components/AlertMessage';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.email.trim() || !form.password) {
      setError('Email and password are required');
      return;
    }
    setLoading(true);
    try {
      const profile = await login(form.email.trim(), form.password);
      const from = location.state?.from?.pathname;
      navigate(from && from !== '/login' ? from : homePathFor(profile.role), { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5" style={{ maxWidth: 460 }}>
      <div className="sq-card p-4">
        <h3 className="page-title">Welcome back</h3>
        <p className="page-sub">Login as customer, staff or branch manager.</p>
        <AlertMessage message={error} onClose={() => setError('')} />

        <form onSubmit={submit} noValidate>
          <div className="mb-3">
            <label className="form-label" htmlFor="email">Email</label>
            <input id="email" type="email" className="form-control" value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })} autoComplete="username" />
          </div>

          <div className="mb-3">
            <label className="form-label" htmlFor="password">Password</label>
            <input id="password" type="password" className="form-control" value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })} autoComplete="current-password" />

            {/* Forgot Password Link */}
            <div className="text-end mt-2">
              <Link to="/forgot-password" className="text-decoration-none">
                Forgot Password?
              </Link>
            </div>
          </div>

          <button className="btn btn-primary w-100" disabled={loading}>
            {loading ? 'Signing in...' : 'Login'}
          </button>
        </form>

        <div className="text-center mt-3">
          New customer? <Link to="/register">Create an account</Link>
        </div>
      </div>
    </div>
  );
}
