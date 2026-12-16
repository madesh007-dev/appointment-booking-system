import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { getErrorMessage } from "../api/client.js";
import InlineError from "../components/InlineError.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      await register({ ...form, fullName: form.fullName.trim(), email: form.email.trim() });
      navigate("/dashboard", { replace: true });
    } catch (requestError) {
      setError(getErrorMessage(requestError, "We couldn't create your account. Please try again."));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="auth-page">
      <div className="auth-decoration">
        <span className="eyebrow">A FRESH START</span>
        <h1>Your time deserves a <em>good plan.</em></h1>
        <p>Create an account to find services, save your appointments, and keep your day in sync.</p>
        <div className="auth-decoration-card"><span>◷</span><div><b>Book at your pace</b><small>Choose the service and time that work for you.</small></div></div>
      </div>
      <div className="auth-panel">
        <span className="eyebrow">GET STARTED</span>
        <h2>Create your account</h2>
        <p className="form-intro">It only takes a moment to get started.</p>
        <InlineError>{error}</InlineError>
        <form className="form-stack" onSubmit={handleSubmit}>
          <label className="field">
            <span>Full name</span>
            <input autoComplete="name" value={form.fullName} onChange={(event) => update("fullName", event.target.value)} required maxLength={120} />
          </label>
          <label className="field">
            <span>Email address</span>
            <input autoComplete="email" type="email" value={form.email} onChange={(event) => update("email", event.target.value)} required maxLength={254} />
          </label>
          <label className="field">
            <span>Password</span>
            <input
              autoComplete="new-password"
              type="password"
              value={form.password}
              onChange={(event) => update("password", event.target.value)}
              required
              minLength={8}
              maxLength={72}
              pattern="(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}"
              title="Use at least 8 characters with uppercase, lowercase, and a number."
            />
            <small>At least 8 characters, including uppercase, lowercase, and a number.</small>
          </label>
          <button className="button button-primary button-full" disabled={submitting}>
            {submitting ? "Creating account..." : "Create account"}
          </button>
        </form>
        <p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p>
      </div>
    </section>
  );
}
