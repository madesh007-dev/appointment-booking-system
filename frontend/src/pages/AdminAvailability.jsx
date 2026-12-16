import { useCallback, useEffect, useState } from "react";
import { availabilityApi, getErrorMessage } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { businessToday, formatDateTime, localDateTimeInput } from "../utils/format.js";

export default function AdminAvailability() {
  const notify = useNotification();
  const [date, setDate] = useState(businessToday());
  const [startsAt, setStartsAt] = useState(localDateTimeInput());
  const [endsAt, setEndsAt] = useState(`${businessToday()}T19:00`);
  const [windows, setWindows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const loadWindows = useCallback(async () => {
    if (!date) return;
    setLoading(true);
    setError("");
    try {
      const response = await availabilityApi.adminList(date);
      setWindows(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Availability couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }, [date]);

  useEffect(() => {
    loadWindows();
  }, [loadWindows]);

  async function createWindow(event) {
    event.preventDefault();
    setError("");
    setSaving(true);
    try {
      await availabilityApi.create({ startsAt, endsAt });
      notify("Availability window added.");
      await loadWindows();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "The availability window couldn't be saved."));
    } finally {
      setSaving(false);
    }
  }

  function changeDate(nextDate) {
    if (!nextDate) return;
    setDate(nextDate);
    setStartsAt(`${nextDate}T10:00`);
    setEndsAt(`${nextDate}T19:00`);
  }

  async function deleteWindow(windowItem) {
    if (!window.confirm(`Remove availability from ${formatDateTime(windowItem.startsAt)}?`)) return;
    setError("");
    try {
      await availabilityApi.remove(windowItem.id);
      notify("Availability window removed.");
      await loadWindows();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "This availability window couldn't be removed."));
    }
  }

  return (
    <section className="content-page">
      <PageHeader eyebrow="ADMINISTRATION" title="Availability" description="Create open windows so customers can find an appointment time." />
      <InlineError onRetry={loadWindows}>{error}</InlineError>
      <div className="availability-layout">
        <div className="panel admin-form-panel">
          <span className="eyebrow">OPEN A TIME WINDOW</span>
          <h2>Add availability</h2>
          <form className="form-stack" onSubmit={createWindow}>
            <label className="field"><span>Start</span><input type="datetime-local" value={startsAt} min={`${date}T00:00`} onChange={(event) => { const value = event.target.value; setStartsAt(value); if (value) { const nextDate = value.slice(0, 10); setDate(nextDate); if (endsAt.slice(0, 10) !== nextDate) setEndsAt(`${nextDate}T19:00`); } }} required /></label>
            <label className="field"><span>End</span><input type="datetime-local" value={endsAt} min={startsAt} onChange={(event) => setEndsAt(event.target.value)} required /></label>
            <p className="form-hint">Open Monday–Friday, 10:00 AM–7:00 PM. Use 15-minute boundaries.</p>
            <button className="button button-primary button-full" disabled={saving}>{saving ? "Saving..." : "Add availability"}</button>
          </form>
        </div>
        <div className="availability-list-panel">
          <div className="section-title-row compact-title">
            <div><span className="eyebrow">SCHEDULE</span><h2>Windows for the day</h2></div>
            <label className="date-filter"><span className="sr-only">Choose date</span><input type="date" value={date} min={businessToday()} onChange={(event) => changeDate(event.target.value)} /></label>
          </div>
          {loading ? <Loading label="Loading availability..." /> : windows.length ? (
            <div className="window-list">
              {windows.map((windowItem) => (
                <article className="window-row" key={windowItem.id}>
                  <span className="window-icon">◷</span>
                  <div><strong>{formatDateTime(windowItem.startsAt)}</strong><small>until {formatDateTime(windowItem.endsAt)}</small></div>
                  <button className="text-button text-danger" type="button" onClick={() => deleteWindow(windowItem)}>Remove</button>
                </article>
              ))}
            </div>
          ) : error ? null : <EmptyState title="No open windows for this date.">Add availability for customers to book this day.</EmptyState>}
        </div>
      </div>
    </section>
  );
}
