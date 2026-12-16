import { useCallback, useEffect, useState } from "react";
import { adminApi, getErrorMessage } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import StatusBadge from "../components/StatusBadge.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { formatDateTime } from "../utils/format.js";

const transitions = {
  PENDING_APPROVAL: ["APPROVED", "REJECTED", "CANCELLED"],
  APPROVED: ["CANCELLED", "COMPLETED"],
};

export default function AdminAppointments() {
  const notify = useNotification();
  const [appointments, setAppointments] = useState([]);
  const [email, setEmail] = useState("");
  const [date, setDate] = useState("");
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);
  const [error, setError] = useState("");

  const loadAppointments = useCallback(async (filters = {}) => {
    setLoading(true);
    setError("");
    try {
      const response = await adminApi.appointments(filters);
      setAppointments(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Appointments couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAppointments();
  }, [loadAppointments]);

  function search(event) {
    event.preventDefault();
    const filters = {};
    if (email.trim()) filters.email = email.trim();
    if (date) filters.date = date;
    loadAppointments(filters);
  }

  async function changeStatus(appointment, status) {
    const label = status.toLowerCase().replaceAll("_", " ");
    if (!window.confirm(`Change appointment #${appointment.id} to ${label}?`)) return;
    setError("");
    setUpdatingId(appointment.id);
    try {
      await adminApi.updateAppointmentStatus(appointment.id, status);
      notify(`Appointment #${appointment.id} updated.`);
      const filters = {};
      if (email.trim()) filters.email = email.trim();
      if (date) filters.date = date;
      await loadAppointments(filters);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "The appointment status couldn't be changed."));
    } finally {
      setUpdatingId(null);
    }
  }

  return (
    <section className="content-page">
      <PageHeader eyebrow="ADMINISTRATION" title="Appointments" description="Search bookings, review customer details, and update status." />
      <form className="filter-bar panel" onSubmit={search}>
        <label className="field"><span>Customer email</span><input type="email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="Search by email" /></label>
        <label className="field"><span>Appointment date</span><input type="date" value={date} onChange={(event) => setDate(event.target.value)} /></label>
        <button className="button button-primary" type="submit">Search</button>
        <button className="button button-quiet" type="button" onClick={() => { setEmail(""); setDate(""); loadAppointments(); }}>Clear</button>
      </form>
      <InlineError onRetry={() => loadAppointments({ ...(email.trim() ? { email: email.trim() } : {}), ...(date ? { date } : {}) })}>{error}</InlineError>
      {loading ? <Loading label="Searching appointments..." /> : appointments.length ? (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>Appointment</th><th>Customer</th><th>Service</th><th>Status</th><th>Manage</th></tr></thead>
            <tbody>
              {appointments.map((appointment) => (
                <tr key={appointment.id}>
                  <td><strong>#{appointment.id}</strong><small>{formatDateTime(appointment.startsAt)}</small></td>
                  <td><strong>{appointment.customerName}</strong><small><a href={`mailto:${appointment.customerEmail}`}>{appointment.customerEmail}</a></small></td>
                  <td><strong>{appointment.serviceName}</strong></td>
                  <td><StatusBadge status={appointment.status} /></td>
                  <td>
                    <select
                      className="status-select"
                      value=""
                      disabled={updatingId === appointment.id || !transitions[appointment.status]}
                      aria-label={`Update status for appointment ${appointment.id}`}
                      onChange={(event) => event.target.value && changeStatus(appointment, event.target.value)}
                    >
                      <option value="">{updatingId === appointment.id ? "Updating..." : "Update status"}</option>
                      {(transitions[appointment.status] || []).map((status) => <option value={status} key={status}>{status.toLowerCase().replaceAll("_", " ")}</option>)}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : error ? null : (
        <EmptyState title="No appointments match this search.">
          Try another date or customer email.
        </EmptyState>
      )}
    </section>
  );
}
