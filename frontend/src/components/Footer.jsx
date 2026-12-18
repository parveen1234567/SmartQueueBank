export default function Footer() {
  return (
    <footer className="footer">
      <div className="container d-flex flex-column flex-md-row justify-content-between gap-1">
        <span>&copy; {new Date().getFullYear()} Smart Queue - Bank Token &amp; Queue Management System</span>
        <span>This system only manages tokens and queues. It never asks for PINs, OTPs or bank passwords.</span>
      </div>
    </footer>
  );
}
