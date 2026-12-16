import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getErrorMessage, serviceApi } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { formatPrice } from "../utils/format.js";

export default function Services() {
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadServices() {
    setLoading(true);
    setError("");
    try {
      const response = await serviceApi.list();
      setServices(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Services couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadServices();
  }, []);

  return (
    <section className="content-page">
      <PageHeader
        eyebrow="FIND YOUR FIT"
        title="Services"
        description="Take a look at what's available, then choose a time that works for you."
      />
      <InlineError onRetry={loadServices}>{error}</InlineError>
      {loading ? <Loading label="Finding available services..." /> : (
        services.length ? (
          <div className="service-grid">
            {services.map((service, index) => (
              <article className="service-card" key={service.id}>
                <div className={`service-icon service-icon-${index % 4}`} aria-hidden="true">
                  {["✳", "◒", "✦", "◷"][index % 4]}
                </div>
                <div className="service-card-meta"><span>{service.durationMinutes} min</span><span>{formatPrice(service.price)}</span></div>
                <h2>{service.name}</h2>
                <p>{service.description}</p>
                <Link className="service-link" to={`/services/${service.id}`}>View details <span aria-hidden="true">↗</span></Link>
              </article>
            ))}
          </div>
        ) : error ? null : (
          <EmptyState title="No services are available just yet.">
            Check back soon or get in touch with the team.
          </EmptyState>
        )
      )}
    </section>
  );
}
