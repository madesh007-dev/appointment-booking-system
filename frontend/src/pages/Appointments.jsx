import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { appointmentApi, getErrorMessage } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import StatusBadge from "../components/StatusBadge.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { formatDateTime } from "../utils/format.js";

export default function Appointments({ range }) {
  const isUpcoming = range === "upcoming";
  const notify = useNotification();
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadAppointments = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const response = await appointmentApi.listMine(range);
      setAppointments(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Appointments couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }, [range]);

  useEffect(() => {
    loadAppointments();
  }, [loadAppointments]);

  async function cancelAppointment(appointment) {
    const confirmed = window.confirm(`Cancel your ${appointment.serviceName} appointment?`);
    if (!confirmed) return;
    try {
      await appointmentApi.cancelMine(appointment.id);
      notify("Appointment cancelled.");
      await loadAppointments();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "This appointment couldn't be cancelled."));
    }
  }

  return (
    <section className="content-page">
      <PageHeader
        eyebrow={isUpcoming ? "WHAT'S NEXT" : "YOUR RECORD"}
        title={isUpcoming ? "My appointments" : "Appointment history"}
        description={isUpcoming ? "Keep an eye on what's coming up." : "A record of past and cancelled appointments."}
        action={isUpcoming && <Link className="button button-primary" to="/services">Find a time</Link>}
      />
      <div className="tabs" role="tablist" aria-label="Appointment list">
        <Link role="tab" aria-selected={isUpcoming} className={isUpcoming ? "tab-active" : ""} to="/appointments">Upcoming</Link>
        <Link role="tab" aria-selected={!isUpcoming} className={!isUpcoming ? "tab-active" : ""} to="/history">History</Link>
      </div>
      <InlineError onRetry={loadAppointments}>{error}</InlineError>
      {loading ? <Loading label="Loading appointments..." /> : appointments.length ? (
        <div className="appointment-list">
          {appointments.map((appointment) => (
            <article className="appointment-card appointment-card-expanded" key={appointment.id}>
              <div className="appointment-date-mark"><span>REF</span><strong>#{appointment.id}</strong></div>
              <div className="appointment-info">
                <h3>{appointment.serviceName}</h3>
                <span>{formatDateTime(appointment.startsAt)}</span>
                <small>{appointment.endsAt ? `Ends ${formatDateTime(appointment.endsAt)}` : ""}</small>
                {appointment.customerNotes && <p className="appointment-note">“{appointment.customerNotes}”</p>}
              </div>
              <div className="appointment-meta">
                <StatusBadge status={appointment.status} />
                {["PENDING_APPROVAL", "APPROVED"].includes(appointment.status) && (
                  <button type="button" className="text-button text-danger" onClick={() => cancelAppointment(appointment)}>
                    Cancel appointment
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      ) : error ? null : (
        <EmptyState title={isUpcoming ? "No upcoming appointments." : "No appointment history yet."}>
          {isUpcoming ? "Your next visit starts with a service that fits." : "Completed and cancelled appointments will be listed here."}
          {isUpcoming && <Link className="button button-primary" to="/services">Browse services</Link>}
        </EmptyState>
      )}
    </section>
  );
}
