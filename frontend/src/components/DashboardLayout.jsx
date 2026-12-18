import Sidebar from './Sidebar';

/** Sidebar layout shared by the staff and admin pages. */
export default function DashboardLayout({ children }) {
  return (
    <div className="dash-wrap">
      <Sidebar />
      <div className="dash-content">{children}</div>
    </div>
  );
}
