export default function Loader({ text = 'Loading...', small = false }) {
  return (
    <div className={`d-flex align-items-center justify-content-center gap-2 text-secondary ${small ? 'py-2' : 'py-5'}`}>
      <div className={`spinner-border text-primary ${small ? 'spinner-border-sm' : ''}`} role="status" />
      <span>{text}</span>
    </div>
  );
}
