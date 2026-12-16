import { Outlet } from "react-router-dom";
import Navbar from "./Navbar.jsx";

export default function AppLayout() {
  const apiRoot = (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api").replace(/\/api\/?$/, "");

  return (
    <div className="app-shell">
      <Navbar />
      <main className="main-content">
        <Outlet />
      </main>
      <footer className="site-footer">
        <div className="footer-inner">
          <span>daybook<span className="brand-period">.</span></span>
          <span>Simple scheduling, made thoughtful.</span>
          <a href={`${apiRoot}/swagger-ui.html`} target="_blank" rel="noreferrer">
            API docs
          </a>
        </div>
      </footer>
    </div>
  );
}
