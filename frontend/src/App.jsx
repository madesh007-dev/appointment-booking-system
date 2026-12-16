import { Navigate, Route, Routes } from "react-router-dom";
import AppLayout from "./components/AppLayout.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import AdminAppointments from "./pages/AdminAppointments.jsx";
import AdminAvailability from "./pages/AdminAvailability.jsx";
import AdminCustomers from "./pages/AdminCustomers.jsx";
import AdminDashboard from "./pages/AdminDashboard.jsx";
import AdminServices from "./pages/AdminServices.jsx";
import Appointments from "./pages/Appointments.jsx";
import BookAppointment from "./pages/BookAppointment.jsx";
import CustomerDashboard from "./pages/CustomerDashboard.jsx";
import Home from "./pages/Home.jsx";
import Login from "./pages/Login.jsx";
import NotFound from "./pages/NotFound.jsx";
import Register from "./pages/Register.jsx";
import ServiceDetails from "./pages/ServiceDetails.jsx";
import Services from "./pages/Services.jsx";

export default function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<Home />} />
        <Route path="services" element={<Services />} />
        <Route path="services/:serviceId" element={<ServiceDetails />} />
        <Route path="register" element={<Register />} />
        <Route path="login" element={<Login />} />
        <Route path="admin/login" element={<Login adminMode />} />
        <Route element={<ProtectedRoute role="CUSTOMER" />}>
          <Route path="dashboard" element={<CustomerDashboard />} />
          <Route path="book/:serviceId" element={<BookAppointment />} />
          <Route path="appointments" element={<Appointments range="upcoming" />} />
          <Route path="history" element={<Appointments range="history" />} />
        </Route>
        <Route element={<ProtectedRoute role="ADMIN" />}>
          <Route path="admin" element={<AdminDashboard />} />
          <Route path="admin/services" element={<AdminServices />} />
          <Route path="admin/appointments" element={<AdminAppointments />} />
          <Route path="admin/availability" element={<AdminAvailability />} />
          <Route path="admin/customers" element={<AdminCustomers />} />
        </Route>
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}
