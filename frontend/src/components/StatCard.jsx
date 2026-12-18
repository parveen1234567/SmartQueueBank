export default function StatCard({ title, value, icon, color = '#0b5ed7' }) {
  return (
    <div className="sq-card stat-card">
      <div className="stat-icon" style={{ background: `${color}1a`, color }}>{icon}</div>
      <div>
        <div className="stat-value">{value}</div>
        <div className="stat-title">{title}</div>
      </div>
    </div>
  );
}
