import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <section className="not-found">
      <span className="eyebrow">404 · NOT FOUND</span>
      <h1>This page took a different turn.</h1>
      <p>The address may be outdated, or the page may have moved.</p>
      <Link className="button button-primary" to="/">Back to daybook</Link>
    </section>
  );
}
