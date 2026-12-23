import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Services from "./pages/Services";
import MyAppointments from "./pages/MyAppointments";
import ProviderDashboard from "./pages/ProviderDashboard";

import AdminDashboard from "./pages/AdminDashboard";
import AdminUsers from "./pages/AdminUsers";
import AdminProviders from "./pages/AdminProviders";
import AdminServices from "./pages/AdminServices";
import AdminAppointments from "./pages/AdminAppointments";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />

        {/* Authentication */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Customer */}
        <Route path="/services" element={<Services />} />
        <Route path="/my-appointments" element={<MyAppointments />} />

        {/* Provider */}
        <Route path="/provider-dashboard" element={<ProviderDashboard />} />

        {/* Admin */}
        <Route path="/admin-dashboard" element={<AdminDashboard />} />
        <Route path="/admin-users" element={<AdminUsers />} />
        <Route path="/admin-providers" element={<AdminProviders />} />
        <Route path="/admin-services" element={<AdminServices />} />
        <Route path="/admin-appointments" element={<AdminAppointments />} />

        {/* Invalid routes */}
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
