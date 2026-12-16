import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function ProtectedRoute({ role }) {
  const { user, isAdmin } = useAuth();
  const location = useLocation();
  const isCustomer = user?.roles?.includes("CUSTOMER") ?? false;

  if (!user) {
    return <Navigate to={role === "ADMIN" ? "/admin/login" : "/login"} replace state={{ from: location }} />;
  }
  if (role === "ADMIN" && !isAdmin) {
    return <Navigate to={isCustomer ? "/dashboard" : "/"} replace />;
  }
  if (role === "CUSTOMER" && !isCustomer) {
    return <Navigate to={isAdmin ? "/admin" : "/"} replace />;
  }
  return <Outlet />;
}
