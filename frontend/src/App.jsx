import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import Footer from './components/Footer';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Register from './pages/Register';
import Login from './pages/Login';
import CustomerDashboard from './pages/CustomerDashboard';
import SelectService from './pages/SelectService';
import GenerateToken from './pages/GenerateToken';
import MyToken from './pages/MyToken';
import TokenHistory from './pages/TokenHistory';
import StaffDashboard from './pages/StaffDashboard';
import AdminDashboard from './pages/AdminDashboard';
import ManageServices from './pages/ManageServices';
import ManageCounters from './pages/ManageCounters';
import ManageStaff from './pages/ManageStaff';
import Analytics from './pages/Analytics';
import ForgotPassword from "./pages/ForgotPassword";

const customer = (el) => <ProtectedRoute roles={['CUSTOMER']}>{el}</ProtectedRoute>;
const staff = (el) => <ProtectedRoute roles={['STAFF']}>{el}</ProtectedRoute>;
const admin = (el) => <ProtectedRoute roles={['ADMIN']}>{el}</ProtectedRoute>;

export default function App() {
  return (
    <>
      <Navbar />
      <main className="app-main">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/register" element={<Register />} />
          <Route path="/login" element={<Login />} />

          <Route path="/customer" element={customer(<CustomerDashboard />)} />
          <Route path="/customer/select-service" element={customer(<SelectService />)} />
          <Route path="/customer/generate" element={customer(<GenerateToken />)} />
          <Route path="/customer/my-token" element={customer(<MyToken />)} />
          <Route path="/customer/my-token/:id" element={customer(<MyToken />)} />
          <Route path="/customer/history" element={customer(<TokenHistory />)} />

          <Route path="/staff" element={staff(<StaffDashboard />)} />

          <Route path="/admin" element={admin(<AdminDashboard />)} />
          <Route path="/admin/services" element={admin(<ManageServices />)} />
          <Route path="/admin/counters" element={admin(<ManageCounters />)} />
          <Route path="/admin/staff" element={admin(<ManageStaff />)} />
          <Route path="/admin/analytics" element={admin(<Analytics />)} />
          <Route
    path="/forgot-password"
    element={<ForgotPassword />}
/>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <Footer />
    </>
  );
}
