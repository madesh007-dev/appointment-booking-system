import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getErrorMessage, serviceApi } from "../api/client.js";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { formatPrice } from "../utils/format.js";

export default function ServiceDetails() {
  const { serviceId } = useParams();
  const { user, isAdmin } = useAuth();
  const [service, setService] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    serviceApi.get(serviceId)
      .then((response) => active && setService(response.data))
      .catch((requestError) => active && setError(getErrorMessage(requestError, "This service couldn't be found.")))
      .finally(() => active && setLoading(false));
    return () => { active = false; };
  }, [serviceId]);

  if (loading) return <Loading label="Loading service..." />;
  if (error || !service) {
    return <section className="content-page"><InlineError>{error || "Service not found."}</InlineError><Link className="text-button" to="/services">Back to services</Link></section>;
  }

  const bookingLink = !user ? "/login" : isAdmin ? "/admin" : `/book/${service.id}`;
  const bookingLabel = !user ? "Sign in to book" : isAdmin ? "Open admin dashboard" : "Choose a time";
  return (
    <section className="content-page detail-page">
      <Link className="back-link" to="/services">← All services</Link>
      <div className="detail-layout">
        <div className="detail-copy">
          <span className="eyebrow">SERVICE DETAILS</span>
          <h1>{service.name}</h1>
          <p>{service.description}</p>
          <div className="detail-facts">
            <div><span>Duration</span><strong>{service.durationMinutes} minutes</strong></div>
            <div><span>Price</span><strong>{formatPrice(service.price)}</strong></div>
          </div>
          <Link className="button button-primary button-large" to={bookingLink}>
            {bookingLabel} <span aria-hidden="true">→</span>
          </Link>
        </div>
        <aside className="detail-aside">
          <span className="detail-aside-icon">✦</span>
          <h2>Make time for you.</h2>
          <p>Appointments are available Monday through Friday. Choose a date to see open times.</p>
          <span className="aside-hours">MON–FRI <b>10:00 AM – 7:00 PM</b></span>
        </aside>
      </div>
    </section>
  );
}
