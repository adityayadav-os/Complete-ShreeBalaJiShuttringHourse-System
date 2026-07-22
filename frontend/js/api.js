// Automatically detect if we are in production or local development
let BASE_URL = '/api'; // Use relative path if frontend is served by Spring Boot (Recommended)

// Fallback for when frontend is opened directly via file:// or different port in dev
if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
    BASE_URL = 'http://localhost:8080/api';
} else if (window.location.protocol === 'file:') {
    // If opened directly from desktop file, you must hardcode your Render URL here later
    BASE_URL = 'http://localhost:8080/api'; 
} else if (window.location.hostname) {
    // Production (Render, etc.) - Assume backend is on the same domain but standard HTTPS port
    // If you host frontend and backend separately, hardcode your Render Backend URL here!
    BASE_URL = `${window.location.protocol}//${window.location.hostname}/api`;
}

const api = {
    getToken() {
        return localStorage.getItem('token');
    },

    getHeaders() {
        const headers = { 'Content-Type': 'application/json' };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        return headers;
    },

    async request(endpoint, options = {}) {
        options.headers = this.getHeaders();
        try {
            const response = await fetch(`${BASE_URL}${endpoint}`, options);
            const data = await response.json();
            if (!response.ok) {
                throw new Error(data.message || 'Something went wrong');
            }
            return data;
        } catch (error) {
            throw error;
        }
    },

    // Public API
    getPublicStock(shopName) {
        return this.request(`/public/products?shopName=${encodeURIComponent(shopName)}`);
    },

    // Auth API
    login(email, password) {
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });
    },

    register(name, email, password, confirmPassword, role) {
        return this.request('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ name, email, password, confirmPassword, role })
        });
    },

    // Customer / Rental Requests
    createRentalRequest(data) {
        return this.request('/requests', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    getMyRequests() {
        return this.request('/requests/my');
    },

    // Admin APIs
    getAllRequests() {
        return this.request('/requests');
    },

    getPendingRequests() {
        return this.request('/requests/pending');
    },

    deliverRequest(requestId, productId) {
        return this.request(`/requests/${requestId}/deliver?productId=${productId}`, {
            method: 'PUT'
        });
    },

    rejectRequest(requestId, reason) {
        return this.request(`/requests/${requestId}/reject`, {
            method: 'PUT',
            body: JSON.stringify({ reason })
        });
    },

    // Invoices
    getAllInvoices() {
        return this.request('/invoices');
    },

    createManualInvoice(data) {
        return this.request('/invoices/manual', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    processReturn(invoiceId, data) {
        return this.request(`/invoices/${invoiceId}/return`, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    updateInvoiceReturnDate(invoiceId, localDate) {
        // Need to send startingDate if required by update logic.
        // We will fetch invoice first to get startingDate or let backend keep it if we only send localDate.
        // In backend, updateInvoice uses both. Wait, we can just send the dates we have.
        return this.request(`/invoices/${invoiceId}`, {
            method: 'PUT',
            body: JSON.stringify({ localDate: localDate })
        });
    },

    updatePayment(invoiceId, data) {
        return this.request(`/invoices/${invoiceId}/payment`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    getReturnBills(invoiceId) {
        return this.request(`/invoices/${invoiceId}/bills`);
    },

    getAllReturnBills() {
        return this.request('/invoices/returns/all');
    },

    // Notifications
    getAdminNotifications() {
        return this.request('/notifications/admin');
    },

    getCustomerNotifications() {
        return this.request('/notifications/me');
    },
    
    // Dashboard Stats
    getStats() {
        return this.request('/dashboard/admin');
    },

    getCustomerDashboard() {
        return this.request('/dashboard/customer');
    },
    
    // Products (Admin view for all products, though Public might be enough)
    getProducts() {
        return this.request('/products');
    },

    addProduct(data) {
        return this.request('/products', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    // Settings
    getSettings() {
        return this.request('/settings');
    },

    updateSettings(data) {
        return this.request('/settings', {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }
};
