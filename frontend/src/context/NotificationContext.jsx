import { createContext, useCallback, useContext, useMemo, useRef, useState } from "react";

const NotificationContext = createContext(null);

export function NotificationProvider({ children }) {
  const [notification, setNotification] = useState(null);
  const timer = useRef(null);

  const notify = useCallback((message, tone = "success") => {
    window.clearTimeout(timer.current);
    setNotification({ message, tone, id: Date.now() });
    timer.current = window.setTimeout(() => setNotification(null), 4200);
  }, []);

  const value = useMemo(() => ({ notify }), [notify]);

  return (
    <NotificationContext.Provider value={value}>
      {children}
      {notification && (
        <div className={`toast toast-${notification.tone}`} role="status" key={notification.id}>
          <span>{notification.message}</span>
          <button
            type="button"
            className="toast-close"
            aria-label="Dismiss notification"
            onClick={() => setNotification(null)}
          >
            ×
          </button>
        </div>
      )}
    </NotificationContext.Provider>
  );
}

export function useNotification() {
  const context = useContext(NotificationContext);
  if (!context) {
    throw new Error("useNotification must be used within NotificationProvider");
  }
  return context.notify;
}
