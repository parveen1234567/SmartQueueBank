import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FaTicket, FaClock, FaBell, FaMobileScreen, FaChartLine, FaShieldHalved } from 'react-icons/fa6';
import { branchApi, serviceApi } from '../api';
import { homePathFor, useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';

const FEATURES = [
  [<FaTicket />, 'Digital tokens', 'Pick a branch and service and get a token in seconds. No paper slips.'],
  [<FaClock />, 'Live queue position', 'See how many people are ahead of you and your estimated waiting time.'],
  [<FaBell />, 'Turn alerts', 'Get a notification and an e-mail when your turn is approaching.'],
  [<FaMobileScreen />, 'Works on any device', 'Responsive design for desktop, tablet and mobile.'],
  [<FaChartLine />, 'Manager analytics', 'Daily statistics, waiting-time and counter performance charts.'],
  [<FaShieldHalved />, 'Secure by design', 'JWT authentication and role-based access. No banking credentials collected.'],
];

export default function Home() {
  const { user } = useAuth();
  const [services, setServices] = useState(null);
  const [branches, setBranches] = useState([]);

  useEffect(() => {
    Promise.all([serviceApi.list(), branchApi.list()])
      .then(([s, b]) => { setServices(s); setBranches(b); })
      .catch(() => setServices([]));
  }, []);

  return (
    <>
      <section className="hero">
        <div className="container">
          <div className="row align-items-center">
            <div className="col-lg-7">
              <h1 className="display-5">Skip the line. Keep your time.</h1>
              <p className="lead mt-3">
                Smart Queue replaces paper tokens and crowded waiting halls with a real-time digital queue for your bank branch.
              </p>
              <div className="d-flex gap-2 mt-4">
                {user ? (
                  <Link to={homePathFor(user.role)} className="btn btn-light btn-lg text-primary fw-semibold">Go to my dashboard</Link>
                ) : (
                  <>
                    <Link to="/register" className="btn btn-light btn-lg text-primary fw-semibold">Get started</Link>
                    <Link to="/login" className="btn btn-outline-light btn-lg">Login</Link>
                  </>
                )}
              </div>
            </div>
            <div className="col-lg-5 mt-4 mt-lg-0">
              <div className="sq-card p-4 text-dark">
                <h6 className="text-uppercase text-secondary">Branches accepting tokens</h6>
                {branches.length === 0 ? <div className="text-secondary">No branches available</div> : (
                  <ul className="list-unstyled mb-0">
                    {branches.map((b) => (
                      <li key={b.id} className="py-1 border-bottom">
                        <strong>{b.name}</strong> <span className="text-secondary">- {b.city}</span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="container py-5">
        <h3 className="page-title text-center mb-4">Why Smart Queue?</h3>
        <div className="row g-4">
          {FEATURES.map(([icon, title, text]) => (
            <div className="col-md-6 col-lg-4" key={title}>
              <div className="sq-card p-4 h-100">
                <div className="feature-icon">{icon}</div>
                <h5>{title}</h5>
                <p className="text-secondary mb-0">{text}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="container pb-5">
        <h3 className="page-title text-center mb-4">Banking services with their own queue</h3>
        {services === null ? <Loader /> : (
          <div className="row g-3">
            {services.map((s) => (
              <div className="col-sm-6 col-lg-4" key={s.id}>
                <div className="sq-card p-3 h-100">
                  <div className="d-flex justify-content-between">
                    <h6 className="mb-1">{s.name}</h6>
                    <span className="badge bg-primary">{s.code}</span>
                  </div>
                  <div className="text-secondary small">{s.description}</div>
                  <div className="small mt-2">Average service time: <strong>{s.avgServiceMinutes} min</strong></div>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </>
  );
}
