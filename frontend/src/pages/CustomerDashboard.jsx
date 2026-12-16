import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { appointmentApi, getErrorMessage, userApi } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import StatusBadge from "../components/StatusBadge.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { formatDateTime } from "../utils/format.js";

export default function CustomerDashboard() {
  const { user } = useAuth();
  const [profile, setProfile] = useState(null);
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([userApi.profile(), appointmentApi.listMine("upcoming")])
      .then(([profileResponse, appointmentResponse]) => {
        if (!active) return;
        setProfile(profileResponse.data);
        setAppointments(appointmentResponse.data);
      })
      .catch((requestError) => active && setError(getErrorMessage(requestError, "Your dashboard couldn't be loaded.")))
      .finally(() => active && setLoading(false));
    return () => { active = false; };
  }, []);

  return (
    <section className="content-page">
      <PageHeader
        eyebrow="YOUR DAYBOOK"
        title={`Good to see you, ${(profile?.fullName || user?.fullName || "").split(" ")[0]}.`}
        description="A little space to see what's next and plan what's after."
        action={<Link className="button button-primary" to="/services">Book an appointment <span aria-hidden="true">→</span></Link>}
      />
      <InlineError>{error}</InlineError>
      {loading ? <Loading label="Loading your daybook..." /> : (
        <>
          <div className="dashboard-stat-row">
            <div className="stat-card stat-card-primary"><span className="stat-icon">◷</span><span className="stat-label">UPCOMING</span><strong>{appointments.length}</strong><small>appointments ahead</small></div>
            <div className="stat-card"><span className="stat-icon">✦</span><span className="stat-label">YOUR ACCOUNT</span><strong className="stat-word">Ready</strong><small>all in one place</small></div>
            <div className="stat-card"><span className="stat-icon">⌂</span><span className="stat-label">YOUR SCHEDULE</span><strong className="stat-word">Simple</strong><small>easy to manage</small></div>
          </div>
          <div className="section-title-row">
            <div><span className="eyebrow">LOOKING AHEAD</span><h2>Upcoming appointments</h2></div>
            <Link className="text-button" to="/appointments">View all <span aria-hidden="true">→</span></Link>
          </div>
          {appointments.length ? (
            <div className="appointment-list">
              {appointments.slice(0, 3).map((appointment) => (
                <article className="appointment-card" key={appointment.id}>
                  <div className="appointment-date-mark"><span>{new Date(`${appointment.startsAt}+05:30`).toLocaleString("en-IN", { month: "short", timeZone: "Asia/Kolkata" })}</span><strong>{new Date(`${appointment.startsAt}+05:30`).toLocaleString("en-IN", { day: "2-digit", timeZone: "Asia/Kolkata" })}</strong></div>
                  <div className="appointment-info"><h3>{appointment.serviceName}</h3><span>{formatDateTime(appointment.startsAt)}</span></div>
                  <StatusBadge status={appointment.status} />
                  <Link className="icon-link" to="/appointments" aria-label={`View ${appointment.serviceName} appointment`}>→</Link>
                </article>
              ))}
            </div>
          ) : error ? null : (
            <EmptyState title="Nothing on the calendar yet.">
              When you book, your upcoming appointments will show up here.
              <Link className="text-button" to="/services">Explore services <span aria-hidden="true">→</span></Link>
            </EmptyState>
          )}
          <div className="dashboard-footer-links">
            <Link to="/history"><span>◷</span><b>Appointment history</b><small>See visits you've completed or changed.</small></Link>
            <Link to="/services"><span>✦</span><b>Explore services</b><small>Find something that fits your day.</small></Link>
          </div>
        </>
      )}
    </section>
  );
}
