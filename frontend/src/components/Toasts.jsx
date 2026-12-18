/** Small floating notices used for real-time WebSocket messages. */
export default function Toasts({ items, onDismiss }) {
  if (!items.length) return null;
  return (
    <div className="toast-area">
      {items.map((t) => (
        <div key={t.id} className="alert alert-primary shadow d-flex justify-content-between align-items-start mb-2" role="alert">
          <span>{t.message}</span>
          <button type="button" className="btn-close" aria-label="Close" onClick={() => onDismiss(t.id)} />
        </div>
      ))}
    </div>
  );
}
