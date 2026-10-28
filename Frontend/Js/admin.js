/**
 * Queue Management System - Admin Module (admin.js)
 * Manages admin authentication, token tracking, queue operations, and status workflows.
 */

const Admin = {
  /**
   * Initializes the Admin Login page logic.
   */
  initLogin() {
    const form = document.getElementById("adminLoginForm");
    if (!form) return;

    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      Common.clearAlert("loginAlert");

      const usernameInput = document.getElementById("username");
      const passwordInput = document.getElementById("password");
      const submitBtn = document.getElementById("loginBtn");

      const username = usernameInput.value.trim();
      const password = passwordInput.value;

      if (!username || !password) {
        Common.showAlert("loginAlert", "Please enter both username and password.", "danger");
        return;
      }

      submitBtn.disabled = true;
      const originalText = submitBtn.textContent;
      submitBtn.innerHTML = '<span class="spinner"></span> Signing in...';

      try {
        const response = await Common.request("/admin/login", {
          method: "POST",
          body: JSON.stringify({ username, password })
        });

        if (response.success) {
          Common.saveAdminSession(response.data);
          window.location.href = "admin-dashboard.html";
        } else {
          Common.showAlert("loginAlert", response.message || "Login failed.", "danger");
        }
      } catch (err) {
        Common.showAlert("loginAlert", err.message || "Invalid credentials.", "danger");
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
      }
    });
  },

  /**
   * Initializes the Admin Dashboard.
   */
  async initDashboard() {
    // 1. Verify Authentication
    try {
      const sessionCheck = await Common.request("/admin/session");
      if (!sessionCheck.success) {
        window.location.href = "admin-login.html";
        return;
      }
      Common.setText("adminUsernameDisplay", sessionCheck.data.username);
    } catch (err) {
      window.location.href = "admin-login.html";
      return;
    }

    // 2. Bind Refresh and Logout buttons
    const refreshBtn = document.getElementById("refreshBtn");
    if (refreshBtn) {
      refreshBtn.addEventListener("click", () => Admin.loadAllData());
    }

    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
      logoutBtn.addEventListener("click", () => Admin.logout());
    }

    // 3. Initial Data Load
    await Admin.loadAllData();
  },

  /**
   * Loads both all tokens and active queue.
   */
  async loadAllData() {
    Common.clearAlert("dashboardAlert");
    await Promise.all([
      Admin.loadAllTokens(),
      Admin.loadActiveQueue()
    ]);
  },

  /**
   * Loads and renders all tokens in the system.
   */
  async loadAllTokens() {
    const tableBody = document.getElementById("allTokensTableBody");
    if (!tableBody) return;

    try {
      const res = await Common.request("/tokens");
      tableBody.innerHTML = "";

      if (!res.data || res.data.length === 0) {
        tableBody.innerHTML = `
          <tr>
            <td colspan="6" class="empty-state">
              <div class="empty-state-icon">📋</div>
              <div class="empty-state-text">No tokens have been generated yet.</div>
            </td>
          </tr>
        `;
        return;
      }

      res.data.forEach(token => {
        const tr = document.createElement("tr");

        // Token ID
        const tdId = document.createElement("td");
        tdId.innerHTML = `<strong>#${token.tokenId}</strong>`;

        // Name
        const tdName = document.createElement("td");
        tdName.textContent = token.customerName;

        // Phone
        const tdPhone = document.createElement("td");
        tdPhone.textContent = token.phoneNumber;

        // Status
        const tdStatus = document.createElement("td");
        tdStatus.appendChild(Common.createStatusBadge(token.status));

        // Time
        const tdTime = document.createElement("td");
        tdTime.textContent = Common.formatDateTime(token.createdAt);

        // Actions
        const tdActions = document.createElement("td");
        tdActions.className = "action-buttons";

        if (token.status === "WAITING") {
          const serveBtn = document.createElement("button");
          serveBtn.className = "btn btn-sm btn-primary";
          serveBtn.textContent = "Serve";
          serveBtn.onclick = () => Admin.updateStatus(token.tokenId, "IN_PROGRESS");
          tdActions.appendChild(serveBtn);

          const cancelBtn = document.createElement("button");
          cancelBtn.className = "btn btn-sm btn-danger";
          cancelBtn.style.marginLeft = "0.4rem";
          cancelBtn.textContent = "Cancel";
          cancelBtn.onclick = () => Admin.confirmCancel(token.tokenId);
          tdActions.appendChild(cancelBtn);
        } else if (token.status === "IN_PROGRESS") {
          const completeBtn = document.createElement("button");
          completeBtn.className = "btn btn-sm btn-secondary";
          completeBtn.style.borderColor = "var(--success-color)";
          completeBtn.style.color = "var(--success-color)";
          completeBtn.textContent = "Complete";
          completeBtn.onclick = () => Admin.updateStatus(token.tokenId, "COMPLETED");
          tdActions.appendChild(completeBtn);

          const cancelBtn = document.createElement("button");
          cancelBtn.className = "btn btn-sm btn-danger";
          cancelBtn.style.marginLeft = "0.4rem";
          cancelBtn.textContent = "Cancel";
          cancelBtn.onclick = () => Admin.confirmCancel(token.tokenId);
          tdActions.appendChild(cancelBtn);
        } else {
          const spanDone = document.createElement("span");
          spanDone.style.color = "var(--text-muted)";
          spanDone.style.fontSize = "0.85rem";
          spanDone.textContent = "No actions available";
          tdActions.appendChild(spanDone);
        }

        tr.appendChild(tdId);
        tr.appendChild(tdName);
        tr.appendChild(tdPhone);
        tr.appendChild(tdStatus);
        tr.appendChild(tdTime);
        tr.appendChild(tdActions);
        tableBody.appendChild(tr);
      });
    } catch (err) {
      Common.showAlert("dashboardAlert", "Error loading tokens: " + err.message, "danger");
    }
  },

  /**
   * Loads and renders the active queue (WAITING & IN_PROGRESS).
   */
  async loadActiveQueue() {
    const queueBody = document.getElementById("activeQueueTableBody");
    const countBadge = document.getElementById("activeQueueCount");
    if (!queueBody) return;

    try {
      const res = await Common.request("/tokens/queue");
      queueBody.innerHTML = "";

      const queue = res.data || [];
      if (countBadge) {
        countBadge.textContent = `${queue.length} active`;
      }

      if (queue.length === 0) {
        queueBody.innerHTML = `
          <tr>
            <td colspan="4" class="empty-state">
              <div class="empty-state-icon">☕</div>
              <div class="empty-state-text">The queue is currently empty.</div>
            </td>
          </tr>
        `;
        return;
      }

      queue.forEach(item => {
        const tr = document.createElement("tr");

        const tdPos = document.createElement("td");
        tdPos.innerHTML = `<strong>${item.queuePosition}</strong>`;

        const tdId = document.createElement("td");
        tdId.innerHTML = `<strong>#${item.tokenId}</strong>`;

        const tdName = document.createElement("td");
        tdName.textContent = item.maskedCustomerName || "Customer";

        const tdStatus = document.createElement("td");
        tdStatus.appendChild(Common.createStatusBadge(item.status));

        tr.appendChild(tdPos);
        tr.appendChild(tdId);
        tr.appendChild(tdName);
        tr.appendChild(tdStatus);
        queueBody.appendChild(tr);
      });
    } catch (err) {
      console.error("Queue load error:", err);
    }
  },

  /**
   * Updates status of a token (e.g. WAITING -> IN_PROGRESS -> COMPLETED).
   */
  async updateStatus(tokenId, newStatus) {
    Common.clearAlert("dashboardAlert");
    try {
      await Common.request(`/tokens/${tokenId}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status: newStatus })
      });
      Common.showAlert("dashboardAlert", `Token #${tokenId} updated to ${newStatus}.`, "success");
      await Admin.loadAllData();
    } catch (err) {
      Common.showAlert("dashboardAlert", err.message || "Failed to update status", "danger");
    }
  },

  /**
   * Confirms and cancels a token.
   */
  async confirmCancel(tokenId) {
    const confirmed = window.confirm(`Are you sure you want to cancel Token #${tokenId}? This action will mark it as CANCELLED.`);
    if (!confirmed) return;

    Common.clearAlert("dashboardAlert");
    try {
      await Common.request(`/tokens/${tokenId}`, {
        method: "DELETE"
      });
      Common.showAlert("dashboardAlert", `Token #${tokenId} has been cancelled.`, "info");
      await Admin.loadAllData();
    } catch (err) {
      Common.showAlert("dashboardAlert", err.message || "Failed to cancel token", "danger");
    }
  },

  /**
   * Handles admin logout.
   */
  async logout() {
    try {
      await Common.request("/admin/logout", { method: "POST" });
    } catch (e) {
      // Ignore network errors on logout
    } finally {
      Common.clearAdminSession();
      window.location.href = "index.html";
    }
  }
};
