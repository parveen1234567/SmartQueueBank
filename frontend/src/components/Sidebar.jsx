import { NavLink } from 'react-router-dom';
import { FaChartPie, FaClipboardList, FaDesktop, FaUsers, FaLayerGroup, FaChartLine } from 'react-icons/fa6';
import { useAuth } from '../context/AuthContext';

const STAFF_LINKS = [['/staff', 'Counter Queue', <FaDesktop key="i" />]];
const ADMIN_LINKS = [
  ['/admin', 'Dashboard', <FaChartPie key="a" />],
  ['/admin/services', 'Services', <FaClipboardList key="b" />],
  ['/admin/counters', 'Counters', <FaLayerGroup key="c" />],
  ['/admin/staff', 'Staff', <FaUsers key="d" />],
  ['/admin/analytics', 'Analytics', <FaChartLine key="e" />],
];

export default function Sidebar() {
  const { user } = useAuth();
  const links = user?.role === 'ADMIN' ? ADMIN_LINKS : STAFF_LINKS;
  return (
    <aside className="sq-sidebar">
      <div className="side-title">{user?.role === 'ADMIN' ? 'Branch Manager' : 'Staff'}</div>
      <ul className="nav flex-column">
        {links.map(([to, label, icon]) => (
          <li className="nav-item" key={to}>
            <NavLink end className="nav-link" to={to}>{icon} {label}</NavLink>
          </li>
        ))}
      </ul>
    </aside>
  );
}
