import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api",
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("appointment-token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export function getErrorMessage(error, fallback = "Something went wrong. Please try again.") {
  return error.response?.data?.message || error.response?.data?.error || fallback;
}

export const authApi = {
  register: (body) => api.post("/auth/register", body),
  login: (body) => api.post("/auth/login", body),
};

export const serviceApi = {
  list: () => api.get("/services"),
  get: (id) => api.get(`/services/${id}`),
};

export const availabilityApi = {
  slots: (serviceId, date) =>
    api.get("/availability", { params: { serviceId, date } }),
  adminList: (date) => api.get("/admin/availability", { params: { date } }),
  create: (body) => api.post("/admin/availability", body),
  remove: (id) => api.delete(`/admin/availability/${id}`),
};

export const appointmentApi = {
  create: (body) => api.post("/appointments", body),
  listMine: (range) => api.get("/appointments", { params: { range } }),
  getMine: (id) => api.get(`/appointments/${id}`),
  cancelMine: (id) => api.post(`/appointments/${id}/cancel`),
};

export const userApi = {
  profile: () => api.get("/users/me"),
};

export const adminApi = {
  dashboard: () => api.get("/admin/dashboard"),
  appointments: (params) => api.get("/admin/appointments", { params }),
  updateAppointmentStatus: (id, status) =>
    api.patch(`/admin/appointments/${id}/status`, { status }),
  customers: () => api.get("/admin/customers"),
  services: () => api.get("/admin/services"),
  createService: (body) => api.post("/admin/services", body),
  updateService: (id, body) => api.put(`/admin/services/${id}`, body),
  deactivateService: (id) => api.delete(`/admin/services/${id}`),
};

export default api;
