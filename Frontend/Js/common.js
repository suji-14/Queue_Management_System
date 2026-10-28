/**
 * Queue Management System - Common Utilities & Shared Functions
 * Handles API communication, safe DOM rendering, and session state.
 */

// Dynamically determine API Base URL
const API_BASE_URL = (window.location.protocol.startsWith("http"))
  ? `${window.location.origin}/api`
  : "http://localhost:8080/api";

const Common = {
  /**
   * Safe wrapper for Fetch API with JSON serialization and credentials support.
   */
  async request(endpoint, options = {}) {
    const url = endpoint.startsWith("http") ? endpoint : `${API_BASE_URL}${endpoint}`;

    const defaultHeaders = {
      "Content-Type": "application/json",
      "Accept": "application/json"
    };

    // Attach customer accessToken from sessionStorage if available
    const customerToken = Common.getCustomerToken();
    if (customerToken && customerToken.accessToken) {
      defaultHeaders["X-Access-Token"] = customerToken.accessToken;
    }

    const config = {
      ...options,
      credentials: "include", // Supports Spring Boot session cookies
      headers: {
        ...defaultHeaders,
        ...(options.headers || {})
      }
    };

    try {
      const response = await fetch(url, config);
      const text = await response.text();
      let data = null;

      try {
        data = text ? JSON.parse(text) : null;
      } catch (err) {
        data = { message: text };
      }

      if (!response.ok) {
        const errorMsg = (data && (data.message || data.error)) || `HTTP ${response.status}: Request failed`;
        const error = new Error(errorMsg);
        error.status = response.status;
        error.data = data;
        throw error;
      }

      return data;
    } catch (error) {
      if (!error.status) {
        // Network connection error
        error.message = "Unable to connect to the server. Please ensure the backend is running at http://localhost:8080.";
      }
      throw error;
    }
  },

  /**
   * Safely set text content of an element without innerHTML risk (prevents XSS).
   */
  setText(elementOrId, text) {
    const el = typeof elementOrId === "string" ? document.getElementById(elementOrId) : elementOrId;
    if (el) {
      el.textContent = text !== null && text !== undefined ? String(text) : "";
    }
  },

  /**
   * Display inline alert message.
   */
  showAlert(containerId, message, type = "danger") {
    const container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = "";
    const alertDiv = document.createElement("div");
    alertDiv.className = `alert alert-${type}`;

    const textSpan = document.createElement("span");
    textSpan.textContent = message;

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.textContent = "×";
    closeBtn.style.cssText = "background:none; border:none; font-size:1.2rem; cursor:pointer; color:inherit;";
    closeBtn.onclick = () => alertDiv.remove();

    alertDiv.appendChild(textSpan);
    alertDiv.appendChild(closeBtn);
    container.appendChild(alertDiv);
  },

  /**
   * Clear alert container.
   */
  clearAlert(containerId) {
    const container = document.getElementById(containerId);
    if (container) {
      container.innerHTML = "";
    }
  },

  /**
   * Generates a styled status badge DOM element.
   */
  createStatusBadge(status) {
    const badge = document.createElement("span");
    const normalized = (status || "").toLowerCase();
    badge.className = `status-badge status-${normalized}`;
    badge.textContent = status || "UNKNOWN";
    return badge;
  },

  /**
   * Format ISO timestamp into clean, user-friendly string.
   */
  formatDateTime(isoString) {
    if (!isoString) return "-";
    try {
      const date = new Date(isoString);
      return date.toLocaleDateString(undefined, {
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit"
      });
    } catch (e) {
      return isoString;
    }
  },

  /**
   * Session Storage Management for Customer Token
   */
  saveCustomerToken(tokenData) {
    sessionStorage.setItem("queuems_customer_token", JSON.stringify(tokenData));
  },

  getCustomerToken() {
    try {
      const val = sessionStorage.getItem("queuems_customer_token");
      return val ? JSON.parse(val) : null;
    } catch (e) {
      return null;
    }
  },

  clearCustomerToken() {
    sessionStorage.removeItem("queuems_customer_token");
  },

  /**
   * Session Storage Management for Admin Login State
   */
  saveAdminSession(adminData) {
    sessionStorage.setItem("queuems_admin", JSON.stringify(adminData));
  },

  getAdminSession() {
    try {
      const val = sessionStorage.getItem("queuems_admin");
      return val ? JSON.parse(val) : null;
    } catch (e) {
      return null;
    }
  },

  clearAdminSession() {
    sessionStorage.removeItem("queuems_admin");
  }
};
