import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { FaBuildingColumns, FaBars } from 'react-icons/fa6';
import { homePathFor, useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);

  const handleLogout = () => {
    logout();
    close();
    navigate('/');
  };

  const customerLinks = [
    ['/customer', 'Dashboard'],
    ['/customer/select-service', 'Get Token'],
    ['/customer/my-token', 'My Token'],
    ['/customer/history', 'History'],
  ];

  return (
    <nav className="navbar navbar-expand-lg sq-navbar navbar-dark sticky-top">
      <div className="container-fluid px-3 px-lg-4">
        <Link className="navbar-brand d-flex align-items-center gap-2" to="/" onClick={close}>
          <FaBuildingColumns /> Smart Queue
        </Link>
        <button className="navbar-toggler sq-toggler" type="button" aria-label="Toggle navigation" onClick={() => setOpen(!open)}>
          <FaBars />
        </button>
        <div className={`collapse navbar-collapse ${open ? 'show' : ''}`}>
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">
            <li className="nav-item"><NavLink end className="nav-link" to="/" onClick={close}>Home</NavLink></li>
            {user?.role === 'CUSTOMER' && customerLinks.map(([to, label]) => (
              <li className="nav-item" key={to}>
                <NavLink end className="nav-link" to={to} onClick={close}>{label}</NavLink>
              </li>
            ))}
            {user && user.role !== 'CUSTOMER' && (
              <li className="nav-item"><NavLink className="nav-link" to={homePathFor(user.role)} onClick={close}>Dashboard</NavLink></li>
            )}
          </ul>
          <div className="d-flex align-items-lg-center flex-column flex-lg-row gap-2">
            {user ? (
              <>
                <span className="text-white-50 small">
                  {user.fullName} <span className="badge bg-light text-primary ms-1">{user.role}</span>
                </span>
                <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>Logout</button>
              </>
            ) : (
              <>
                <Link className="btn btn-outline-light btn-sm" to="/login" onClick={close}>Login</Link>
                <Link className="btn btn-light btn-sm text-primary fw-semibold" to="/register" onClick={close}>Register</Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
