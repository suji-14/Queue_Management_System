/**
 * Queue Management System - Customer Module (customer.js)
 * Handles token generation, live queue polling, waiting time estimation, and token cancellation.
 */

const Customer = {
  pollingTimer: null,

  /**
   * Initializes the Customer Token Request page (customer.html).
   */
  initRequestPage() {
    const form = document.getElementById("customerTokenForm");
    if (!form) return;

    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      Common.clearAlert("customerAlert");

      const nameInput = document.getElementById("customerName");
      const phoneInput = document.getElementById("phoneNumber");
      const submitBtn = document.getElementById("getTokenBtn");

      const customerName = nameInput.value.trim();
      const phoneNumber = phoneInput.value.trim();

      // Frontend Validations
      if (!customerName || customerName.length < 2 || customerName.length > 100) {
        Common.showAlert("customerAlert", "Please enter a valid customer name (2-100 characters).", "danger");
        nameInput.focus();
        return;
      }

      const phoneRegex = /^[0-9+()\-\s]{7,20}$/;
      if (!phoneNumber || !phoneRegex.test(phoneNumber)) {
        Common.showAlert("customerAlert", "Please enter a valid phone number (7-20 digits).", "danger");
        phoneInput.focus();
        return;
      }

      // Prevent duplicate submissions
      submitBtn.disabled = true;
      const originalText = submitBtn.textContent;
      submitBtn.innerHTML = '<span class="spinner"></span> Generating Token...';

      try {
        const response = await Common.request("/tokens", {
          method: "POST",
          body: JSON.stringify({ customerName, phoneNumber })
        });

        if (response.success && response.data) {
          // Store token and security access key in sessionStorage
          Common.saveCustomerToken(response.data);
          window.location.href = "customer-dashboard.html";
        } else {
          Common.showAlert("customerAlert", response.message || "Failed to generate token.", "danger");
        }
      } catch (err) {
        Common.showAlert("customerAlert", err.message || "Unable to generate token.", "danger");
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
      }
    });
  },

  /**
   * Initializes the Customer Dashboard page (customer-dashboard.html).
   */
  async initDashboard() {
    let tokenData = Common.getCustomerToken();

    // Check URL parameters for direct bookmarking/linking (e.g. ?id=1&token=xyz)
    const urlParams = new URLSearchParams(window.location.search);
    const paramId = urlParams.get("id");
    const paramToken = urlParams.get("token");

    if (paramId && paramToken) {
      tokenData = { tokenId: Number(paramId), accessToken: paramToken };
      Common.saveCustomerToken(tokenData);
    }

    if (!tokenData || !tokenData.tokenId) {
      Common.showAlert("dashboardAlert", "No active token found. Please generate a token first.", "info");
      document.getElementById("tokenDetailsSection")?.style.setProperty("display", "none");
      document.getElementById("noTokenSection")?.style.setProperty("display", "block");
      return;
    }

    // Bind action buttons
    const cancelBtn = document.getElementById("cancelTokenBtn");
    if (cancelBtn) {
      cancelBtn.addEventListener("click", () => Customer.confirmCancelMyToken());
    }

    const refreshBtn = document.getElementById("refreshDashboardBtn");
    if (refreshBtn) {
      refreshBtn.addEventListener("click", () => Customer.loadDashboardData());
    }

    const newBtn = document.getElementById("getAnotherTokenBtn");
    if (newBtn) {
      newBtn.addEventListener("click", () => {
        Common.clearCustomerToken();
        window.location.href = "customer.html";
      });
    }

    // Initial load
    await Customer.loadDashboardData();

    // Set up auto-refresh polling (every 7 seconds)
    Customer.startPolling();

    // Stop polling when page is hidden to save battery & network
    document.addEventListener("visibilitychange", () => {
      if (document.hidden) {
        Customer.stopPolling();
      } else {
        Customer.loadDashboardData();
        Customer.startPolling();
      }
    });

    window.addEventListener("beforeunload", () => {
      Customer.stopPolling();
    });
  },

  /**
   * Loads both my token status, waiting time estimate, and active queue.
   */
  async loadDashboardData() {
    await Promise.all([
      Customer.loadMyToken(),
      Customer.loadWaitingTime(),
      Customer.loadActiveQueue()
    ]);
  },

  /**
   * Fetches the customer's own token details.
   */
  async loadMyToken() {
    const tokenData = Common.getCustomerToken();
    if (!tokenData || !tokenData.tokenId) return;

    try {
      const res = await Common.request(`/tokens/${tokenData.tokenId}?accessToken=${encodeURIComponent(tokenData.accessToken || "")}`);
      if (res.success && res.data) {
        const token = res.data;

        Common.setText("displayTokenNumber", `#${token.tokenId}`);
        Common.setText("displayCustomerName", token.customerName);
        Common.setText("displayCreatedAt", Common.formatDateTime(token.createdAt));

        const badgeContainer = document.getElementById("displayStatusBadge");
        if (badgeContainer) {
          badgeContainer.innerHTML = "";
          badgeContainer.appendChild(Common.createStatusBadge(token.status));
        }

        // Disable cancel button if completed or cancelled
        const cancelBtn = document.getElementById("cancelTokenBtn");
        if (cancelBtn) {
          if (token.status === "COMPLETED" || token.status === "CANCELLED") {
            cancelBtn.disabled = true;
            cancelBtn.style.display = "none";
          } else {
            cancelBtn.disabled = false;
            cancelBtn.style.display = "inline-flex";
          }
        }
      }
    } catch (err) {
      console.warn("Could not refresh token details:", err.message);
    }
  },

  /**
   * Fetches estimated waiting time.
   */
  async loadWaitingTime() {
    const tokenData = Common.getCustomerToken();
    if (!tokenData || !tokenData.tokenId) return;

    try {
      const res = await Common.request(`/tokens/${tokenData.tokenId}/waiting-time?accessToken=${encodeURIComponent(tokenData.accessToken || "")}`);
      if (res.success && res.data) {
        const wait = res.data;

        Common.setText("estimateMinutes", `${wait.estimatedWaitTimeMinutes} mins`);
        Common.setText("estimateMessage", wait.statusMessage);
        Common.setText("estimateDisclaimer", wait.disclaimer);
        Common.setText("customersAheadCount", `${wait.customersAhead} ahead`);
      }
    } catch (err) {
      console.warn("Could not calculate waiting time:", err.message);
    }
  },

  /**
   * Loads the public active queue.
   */
  async loadActiveQueue() {
    const tableBody = document.getElementById("customerQueueTableBody");
    if (!tableBody) return;

    try {
      const res = await Common.request("/tokens/queue");
      tableBody.innerHTML = "";

      const queue = res.data || [];
      const currentToken = Common.getCustomerToken();

      if (queue.length === 0) {
        tableBody.innerHTML = `
          <tr>
            <td colspan="4" class="empty-state">
              <div class="empty-state-icon">✨</div>
              <div class="empty-state-text">The queue is currently empty.</div>
            </td>
          </tr>
        `;
        return;
      }

      queue.forEach(item => {
        const tr = document.createElement("tr");

        // Highlight my own token row
        if (currentToken && item.tokenId === currentToken.tokenId) {
          tr.style.backgroundColor = "var(--primary-light)";
        }

        const tdPos = document.createElement("td");
        tdPos.innerHTML = `<strong>${item.queuePosition}</strong>`;

        const tdId = document.createElement("td");
        tdId.innerHTML = `<strong>#${item.tokenId}</strong>`;
        if (currentToken && item.tokenId === currentToken.tokenId) {
          tdId.innerHTML += ' <span style="font-size:0.75rem; color:var(--primary-color); font-weight:700;">(YOU)</span>';
        }

        const tdName = document.createElement("td");
        tdName.textContent = item.maskedCustomerName || "Customer";

        const tdStatus = document.createElement("td");
        tdStatus.appendChild(Common.createStatusBadge(item.status));

        tr.appendChild(tdPos);
        tr.appendChild(tdId);
        tr.appendChild(tdName);
        tr.appendChild(tdStatus);
        tableBody.appendChild(tr);
      });
    } catch (err) {
      console.warn("Queue load error:", err);
    }
  },

  /**
   * Confirms and cancels the customer's own token.
   */
  async confirmCancelMyToken() {
    const tokenData = Common.getCustomerToken();
    if (!tokenData || !tokenData.tokenId) return;

    const confirmed = window.confirm(`Are you sure you want to cancel your Token #${tokenData.tokenId}?`);
    if (!confirmed) return;

    Common.clearAlert("dashboardAlert");
    try {
      const res = await Common.request(`/tokens/${tokenData.tokenId}`, {
        method: "DELETE"
      });

      if (res.success) {
        Common.showAlert("dashboardAlert", "Your token has been cancelled.", "info");
        await Customer.loadDashboardData();
      }
    } catch (err) {
      Common.showAlert("dashboardAlert", err.message || "Unable to cancel token.", "danger");
    }
  },

  /**
   * Start polling every 7 seconds.
   */
  startPolling() {
    Customer.stopPolling();
    Customer.pollingTimer = setInterval(() => {
      Customer.loadDashboardData();
    }, 7000);
  },

  /**
   * Stop polling.
   */
  stopPolling() {
    if (Customer.pollingTimer) {
      clearInterval(Customer.pollingTimer);
      Customer.pollingTimer = null;
    }
  }
};
