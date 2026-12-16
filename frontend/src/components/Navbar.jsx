import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const notify = useNotification();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    notify("You have been logged out.");
    navigate("/");
  }

  return (
    <header className="site-header">
      <div className="nav-shell">
        <Link className="brand" to="/" aria-label="Daybook home">
          <span className="brand-mark">d</span>
          <span>daybook<span className="brand-period">.</span></span>
        </Link>
        <nav className="main-nav" aria-label="Main navigation">
          <NavLink to="/services">Services</NavLink>
          {user && !isAdmin && <NavLink to="/dashboard">Dashboard</NavLink>}
          {user && !isAdmin && <NavLink to="/appointments">My appointments</NavLink>}
          {user && !isAdmin && <NavLink to="/history">History</NavLink>}
          {user && isAdmin && <NavLink to="/admin">Admin</NavLink>}
        </nav>
        <div className="nav-actions">
          {user ? (
            <>
              <span className="nav-user">{user.fullName}</span>
              <button type="button" className="button button-quiet button-small" onClick={handleLogout}>
                Log out
              </button>
            </>
          ) : (
            <>
              <Link className="nav-login" to="/login">Log in</Link>
              <Link className="button button-primary button-small" to="/register">Get started</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
