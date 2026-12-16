import { createContext, useContext, useMemo, useState } from "react";
import { authApi } from "../api/client.js";

const AuthContext = createContext(null);
const STORAGE_KEY = "appointment-user";
const TOKEN_KEY = "appointment-token";

function readStoredUser() {
  try {
    const stored = sessionStorage.getItem(STORAGE_KEY);
    return stored ? JSON.parse(stored) : null;
  } catch {
    sessionStorage.removeItem(STORAGE_KEY);
    sessionStorage.removeItem(TOKEN_KEY);
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser);

  function applyAuth(response) {
    sessionStorage.setItem(TOKEN_KEY, response.token);
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(response.user));
    setUser(response.user);
    return response.user;
  }

  async function login(credentials) {
    const response = await authApi.login(credentials);
    return applyAuth(response.data);
  }

  async function register(details) {
    const response = await authApi.register(details);
    return applyAuth(response.data);
  }

  function logout() {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(STORAGE_KEY);
    setUser(null);
  }

  const value = useMemo(
    () => ({ user, login, register, logout, isAdmin: user?.roles?.includes("ADMIN") ?? false }),
    [user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}
