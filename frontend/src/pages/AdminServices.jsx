import { useCallback, useEffect, useState } from "react";
import { adminApi, getErrorMessage } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { formatPrice } from "../utils/format.js";

const blankForm = { name: "", description: "", durationMinutes: "30", price: "", active: true };

export default function AdminServices() {
  const notify = useNotification();
  const [services, setServices] = useState([]);
  const [form, setForm] = useState(blankForm);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const loadServices = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const response = await adminApi.services();
      setServices(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Services couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadServices();
  }, [loadServices]);

  function setField(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function editService(service) {
    setEditingId(service.id);
    setForm({
      name: service.name,
      description: service.description,
      durationMinutes: String(service.durationMinutes),
      price: String(service.price),
      active: service.active,
    });
    document.getElementById("service-form-title")?.scrollIntoView({ behavior: "smooth", block: "center" });
  }

  function resetForm() {
    setEditingId(null);
    setForm(blankForm);
  }

  async function submitService(event) {
    event.preventDefault();
    setError("");
    setSaving(true);
    const body = {
      ...form,
      name: form.name.trim(),
      description: form.description.trim(),
      durationMinutes: Number(form.durationMinutes),
      price: Number(form.price),
      active: Boolean(form.active),
    };
    try {
      if (editingId) {
        await adminApi.updateService(editingId, body);
        notify("Service updated.");
      } else {
        await adminApi.createService(body);
        notify("Service created.");
      }
      resetForm();
      await loadServices();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "The service couldn't be saved."));
    } finally {
      setSaving(false);
    }
  }

  async function deactivate(service) {
    if (!window.confirm(`Deactivate “${service.name}”? Existing bookings will be kept.`)) return;
    setError("");
    try {
      await adminApi.deactivateService(service.id);
      notify("Service deactivated.");
      await loadServices();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "The service couldn't be deactivated."));
    }
  }

  return (
    <section className="content-page">
      <PageHeader eyebrow="ADMINISTRATION" title="Services" description="Keep the service list clear and up to date." />
      <InlineError onRetry={loadServices}>{error}</InlineError>
      <div className="admin-service-layout">
        <div>
          <div className="section-title-row compact-title"><div><span className="eyebrow">CATALOG</span><h2>All services <span className="count-pill">{services.length}</span></h2></div></div>
          {loading ? <Loading label="Loading services..." /> : services.length ? (
            <div className="admin-service-list">
              {services.map((service) => (
                <article className={`admin-service-row ${!service.active ? "service-inactive" : ""}`} key={service.id}>
                  <div className="service-icon service-icon-0">✦</div>
                  <div className="admin-service-info">
                    <div className="service-name-row"><h3>{service.name}</h3><span className={`active-pill ${service.active ? "is-active" : "is-inactive"}`}>{service.active ? "Active" : "Inactive"}</span></div>
                    <p>{service.description}</p>
                    <span className="admin-service-meta">{service.durationMinutes} min <i>·</i> {formatPrice(service.price)}</span>
                  </div>
                  <div className="row-actions">
                    <button className="button button-quiet button-small" type="button" onClick={() => editService(service)}>Edit</button>
                    {service.active && <button className="text-button text-danger" type="button" onClick={() => deactivate(service)}>Deactivate</button>}
                  </div>
                </article>
              ))}
            </div>
          ) : error ? null : (
            <EmptyState title="No services have been added yet." />
          )}
        </div>
        <aside className="panel admin-form-panel">
          <span className="eyebrow">{editingId ? "UPDATE CATALOG" : "ADD TO CATALOG"}</span>
          <h2 id="service-form-title">{editingId ? "Edit service" : "New service"}</h2>
          <form className="form-stack" onSubmit={submitService}>
            <label className="field"><span>Service name</span><input value={form.name} onChange={(event) => setField("name", event.target.value)} required maxLength={120} /></label>
            <label className="field"><span>Description</span><textarea value={form.description} onChange={(event) => setField("description", event.target.value)} required rows={3} maxLength={5000} /></label>
            <div className="form-row">
              <label className="field"><span>Duration (minutes)</span><input type="number" min="1" step="1" value={form.durationMinutes} onChange={(event) => setField("durationMinutes", event.target.value)} required /></label>
              <label className="field"><span>Price (INR)</span><input type="number" min="0" step="0.01" value={form.price} onChange={(event) => setField("price", event.target.value)} required /></label>
            </div>
            {editingId && <label className="check-field"><input type="checkbox" checked={form.active} onChange={(event) => setField("active", event.target.checked)} /><span>Service is active</span></label>}
            <button className="button button-primary button-full" disabled={saving}>{saving ? "Saving..." : editingId ? "Save changes" : "Add service"}</button>
            {editingId && <button className="button button-quiet button-full" type="button" onClick={resetForm}>Cancel editing</button>}
          </form>
        </aside>
      </div>
    </section>
  );
}
