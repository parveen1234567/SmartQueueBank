const COLORS = {
  WAITING: 'warning text-dark',
  CALLED: 'info text-dark',
  SERVING: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'secondary',
  SKIPPED: 'danger',
};

export default function StatusBadge({ status }) {
  return <span className={`badge rounded-pill bg-${COLORS[status] || 'secondary'}`}>{status}</span>;
}
