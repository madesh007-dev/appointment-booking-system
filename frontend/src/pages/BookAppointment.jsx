import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { appointmentApi, availabilityApi, getErrorMessage, serviceApi } from "../api/client.js";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { businessToday, formatDate, formatPrice, formatTime } from "../utils/format.js";

export default function BookAppointment() {
  const { serviceId } = useParams();
  const notify = useNotification();
  const [service, setService] = useState(null);
  const [date, setDate] = useState(businessToday());
  const [slots, setSlots] = useState([]);
  const [selected, setSelected] = useState(null);
  const [notes, setNotes] = useState("");
  const [booking, setBooking] = useState(null);
  const [loadingService, setLoadingService] = useState(true);
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    serviceApi.get(serviceId)
      .then((response) => active && setService(response.data))
      .catch((requestError) => active && setError(getErrorMessage(requestError, "This service couldn't be found.")))
      .finally(() => active && setLoadingService(false));
    return () => { active = false; };
  }, [serviceId]);

  useEffect(() => {
    if (!serviceId || !date) return undefined;
    let active = true;
    setLoadingSlots(true);
    setSelected(null);
    setError("");
    availabilityApi.slots(serviceId, date)
      .then((response) => active && setSlots(response.data))
      .catch((requestError) => active && setError(getErrorMessage(requestError, "Available times couldn't be loaded.")))
      .finally(() => active && setLoadingSlots(false));
    return () => { active = false; };
  }, [serviceId, date]);

  const selectedSlot = useMemo(
    () => slots.find((slot) => slot.availabilityId === selected?.availabilityId && slot.startsAt === selected?.startsAt),
    [slots, selected],
  );

  async function handleSubmit(event) {
    event.preventDefault();
    if (!selectedSlot) {
      setError("Choose an available time before continuing.");
      return;
    }
    setError("");
    setSubmitting(true);
    try {
      const response = await appointmentApi.create({
        serviceId: Number(serviceId),
        availabilityId: selectedSlot.availabilityId,
        startsAt: selectedSlot.startsAt,
        customerNotes: notes.trim() || null,
      });
      setBooking(response.data);
      notify("Your appointment request has been sent.");
    } catch (requestError) {
      setError(getErrorMessage(requestError, "That time may have just been booked. Choose another available time."));
      if (requestError.response?.status === 409) {
        const response = await availabilityApi.slots(serviceId, date).catch(() => null);
        if (response) setSlots(response.data);
        setSelected(null);
      }
    } finally {
      setSubmitting(false);
    }
  }

  if (loadingService) return <Loading label="Preparing your booking..." />;
  if (!service) return <section className="content-page"><InlineError>{error || "Service not found."}</InlineError><Link to="/services">Browse services</Link></section>;

  if (booking) {
    return (
      <section className="confirmation-page">
        <div className="confirmation-icon">✓</div>
        <span className="eyebrow">REQUEST RECEIVED</span>
        <h1>You're on the calendar.</h1>
        <p>Your booking request is in. An administrator will review and approve it.</p>
        <div className="confirmation-card">
          <div className="confirmation-row"><span>Reference</span><strong>#{booking.id}</strong></div>
          <div className="confirmation-row"><span>Service</span><strong>{booking.serviceName}</strong></div>
          <div className="confirmation-row"><span>Date &amp; time</span><strong>{formatDate(booking.startsAt.slice(0, 10))} · {formatTime(booking.startsAt)}</strong></div>
          <div className="confirmation-row"><span>Status</span><strong>Awaiting approval</strong></div>
        </div>
        <div className="confirmation-actions">
          <Link className="button button-primary" to="/appointments">View my appointments</Link>
          <Link className="button button-quiet" to="/services">Explore more services</Link>
        </div>
      </section>
    );
  }

  return (
    <section className="content-page booking-page">
      <PageHeader
        eyebrow="MAKE IT YOURS"
        title="Book an appointment"
        description="Choose a date and we'll show the times that are still open."
      />
      <div className="booking-layout">
        <form className="booking-form panel" onSubmit={handleSubmit}>
          <InlineError>{error}</InlineError>
          <div className="booking-step">
            <span className="step-count">1</span>
            <div className="step-body">
              <h2>Choose a date</h2>
              <label className="field">
                <span>Appointment date</span>
                <input type="date" value={date} min={businessToday()} onChange={(event) => setDate(event.target.value)} required />
              </label>
            </div>
          </div>
          <div className="booking-step">
            <span className="step-count">2</span>
            <div className="step-body">
              <h2>Pick a time</h2>
              <p className="muted">{date ? formatDate(date) : "Select a date"} · Times shown in India Standard Time</p>
              {loadingSlots ? <Loading label="Checking availability..." /> : (
                slots.length ? (
                  <div className="slot-grid" role="group" aria-label="Available appointment times">
                    {slots.map((slot) => (
                      <button
                        key={`${slot.availabilityId}-${slot.startsAt}`}
                        type="button"
                        className={`slot-option ${selected?.startsAt === slot.startsAt ? "slot-selected" : ""}`}
                        onClick={() => setSelected(slot)}
                        aria-pressed={selected?.startsAt === slot.startsAt}
                      >
                        {formatTime(slot.startsAt)}
                      </button>
                    ))}
                  </div>
                ) : error ? null : (
                  <p className="subtle-empty">No times are available on this date. Try another weekday.</p>
                )
              )}
            </div>
          </div>
          <div className="booking-step">
            <span className="step-count">3</span>
            <div className="step-body">
              <h2>Anything we should know?</h2>
              <label className="field">
                <span>Notes <small>(optional)</small></span>
                <textarea value={notes} onChange={(event) => setNotes(event.target.value)} maxLength={1000} rows={3} placeholder="Share a note for the team" />
              </label>
            </div>
          </div>
          <button className="button button-primary button-full" disabled={submitting || loadingSlots || !selectedSlot}>
            {submitting ? "Sending request..." : "Request appointment"}
          </button>
        </form>
        <aside className="booking-summary panel">
          <span className="eyebrow">YOUR APPOINTMENT</span>
          <h2>{service.name}</h2>
          <p>{service.description}</p>
          <div className="summary-rule" />
          <div className="summary-line"><span>Duration</span><strong>{service.durationMinutes} min</strong></div>
          <div className="summary-line"><span>Price</span><strong>{formatPrice(service.price)}</strong></div>
          {selectedSlot && (
            <div className="summary-selected">
              <span>Selected time</span>
              <strong>{formatTime(selectedSlot.startsAt)} – {formatTime(selectedSlot.endsAt)}</strong>
              <small>{formatDate(selectedSlot.startsAt.slice(0, 10))}</small>
            </div>
          )}
          <p className="summary-note">Your request is pending until an administrator approves it. Pending bookings hold the selected time.</p>
        </aside>
      </div>
    </section>
  );
}
