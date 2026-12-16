import { useEffect, useState } from "react";
import { adminApi, getErrorMessage } from "../api/client.js";
import EmptyState from "../components/EmptyState.jsx";
import InlineError from "../components/InlineError.jsx";
import Loading from "../components/Loading.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { formatDateTime } from "../utils/format.js";

export default function AdminCustomers() {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadCustomers() {
    setLoading(true);
    setError("");
    try {
      const response = await adminApi.customers();
      setCustomers(response.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Customer records couldn't be loaded."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  return (
    <section className="content-page">
      <PageHeader eyebrow="ADMINISTRATION" title="Customers" description="Review registered customer accounts and their contact details." />
      <InlineError onRetry={loadCustomers}>{error}</InlineError>
      {loading ? <Loading label="Loading customers..." /> : customers.length ? (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>Customer</th><th>Email</th><th>Joined</th><th>Account</th></tr></thead>
            <tbody>
              {customers.map((customer) => (
                <tr key={customer.id}>
                  <td><div className="customer-cell"><span className="customer-avatar">{customer.fullName.slice(0, 1).toUpperCase()}</span><strong>{customer.fullName}</strong></div></td>
                  <td><a href={`mailto:${customer.email}`}>{customer.email}</a></td>
                  <td>{formatDateTime(customer.createdAt)}</td>
                  <td><span className={`active-pill ${customer.enabled ? "is-active" : "is-inactive"}`}>{customer.enabled ? "Active" : "Disabled"}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : error ? null : <EmptyState title="No customer accounts yet.">Customer registrations will appear here.</EmptyState>}
    </section>
  );
}
