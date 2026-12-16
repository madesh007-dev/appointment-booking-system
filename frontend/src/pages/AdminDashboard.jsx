import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { adminApi, getErrorMessage } from "../api/client.js";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";

const links = [
  { to: "/admin/appointments", icon: "◷", title: "Appointments", description: "Search, review, and update booking status." },
  { to: "/admin/services", icon: "✦", title: "Services", description: "Add, edit, or deactivate services." },
  { to: "/admin/availability", icon: "▦", title: "Availability", description: "Open and manage booking windows." },
  { to: "/admin/customers", icon: "♧", title: "Customers", description: "View registered customer details." },
];

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadStats() {
    setLoading(true);
    setError("");
    try {
      const response = await adminApi.dashboard();
      setStats(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Dashboard statistics couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadStats();
  }, []);

  return (
    <section className="content-page">
      <PageHeader
        eyebrow="ADMINISTRATION"
        title="The overview"
        description="A clear view of today's bookings and the tools to keep things moving."
      />
      <InlineError onRetry={loadStats}>{error}</InlineError>
      {loading ? <Loading label="Loading dashboard..." /> : stats && (
        <div className="admin-stat-grid">
          <div className="admin-stat admin-stat-highlight"><span>AWAITING APPROVAL</span><strong>{stats.pendingApproval}</strong><small>needs a decision</small></div>
          <div className="admin-stat"><span>APPROVED</span><strong>{stats.approved}</strong><small>upcoming bookings</small></div>
          <div className="admin-stat"><span>COMPLETED</span><strong>{stats.completed}</strong><small>finished appointments</small></div>
          <div className="admin-stat"><span>CANCELLED</span><strong>{stats.cancelled}</strong><small>cancelled bookings</small></div>
        </div>
      )}
      <div className="section-title-row admin-tools-heading">
        <div><span className="eyebrow">KEEP THINGS IN SYNC</span><h2>Manage your business</h2></div>
        <Link className="text-button" to="/admin/appointments">All appointments <span aria-hidden="true">→</span></Link>
      </div>
      <div className="admin-tool-grid">
        {links.map((link) => (
          <Link className="admin-tool-card" to={link.to} key={link.to}>
            <span className="admin-tool-icon">{link.icon}</span>
            <span><strong>{link.title}</strong><small>{link.description}</small></span>
            <span className="admin-tool-arrow" aria-hidden="true">↗</span>
          </Link>
        ))}
      </div>
    </section>
  );
}
