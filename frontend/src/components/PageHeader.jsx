export default function PageHeader({ title, subtitle, children }) {
  return (
    <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
      <div>
        <h3 className="page-title mb-0">{title}</h3>
        {subtitle && <div className="page-sub">{subtitle}</div>}
      </div>
      <div className="d-flex gap-2 align-items-center">{children}</div>
    </div>
  );
}
