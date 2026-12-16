import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { getErrorMessage } from "../api/client.js";
import InlineError from "../components/InlineError.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Login({ adminMode = false }) {
  const { login, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      const signedInUser = await login({ email: email.trim(), password });
      if (adminMode && !signedInUser.roles.includes("ADMIN")) {
        logout();
        setError("This account does not have administrator access.");
        return;
      }
      if (!adminMode && signedInUser.roles.includes("ADMIN")) {
        navigate("/admin", { replace: true });
        return;
      }
      navigate(location.state?.from?.pathname || (adminMode ? "/admin" : "/dashboard"), { replace: true });
    } catch (requestError) {
      setError(getErrorMessage(requestError, "We couldn't sign you in. Check your details and try again."));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="auth-page">
      <div className="auth-decoration">
        <span className="eyebrow">WELCOME BACK</span>
        <h1>Make a little room for <em>you.</em></h1>
        <p>Your plans and appointments are right where you left them.</p>
        <div className="auth-decoration-card"><span>✦</span><div><b>A calmer way to plan</b><small>Your schedule, all in one place.</small></div></div>
      </div>
      <div className="auth-panel">
        <span className="eyebrow">{adminMode ? "ADMINISTRATOR" : "YOUR DAYBOOK"}</span>
        <h2>{adminMode ? "Admin sign in" : "Welcome back"}</h2>
        <p className="form-intro">Sign in to continue to your account.</p>
        <InlineError>{error}</InlineError>
        <form className="form-stack" onSubmit={handleSubmit}>
          <label className="field">
            <span>Email address</span>
            <input autoComplete="email" type="email" value={email} onChange={(event) => setEmail(event.target.value)} required maxLength={254} />
          </label>
          <label className="field">
            <span>Password</span>
            <input autoComplete="current-password" type="password" value={password} onChange={(event) => setPassword(event.target.value)} required />
          </label>
          <button className="button button-primary button-full" disabled={submitting}>
            {submitting ? "Signing in..." : "Sign in"}
          </button>
        </form>
        {!adminMode && <p className="auth-switch">New here? <Link to="/register">Create an account</Link></p>}
        {adminMode && <p className="auth-switch"><Link to="/login">Customer sign in</Link></p>}
      </div>
    </section>
  );
}
