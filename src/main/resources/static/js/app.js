const app = {
    state: {
        user: null, // { email, name, role }
        isLoginMode: true,
        currentInvoice: null,
        currentRequest: null,
        products: []
    },

    init() {
        this.checkAuth();
        this.loadPublicStock();
    },

    showToast(message, type = 'success') {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.innerHTML = `<i class="fa-solid fa-${type === 'success' ? 'circle-check' : 'circle-exclamation'}"></i> ${message}`;
        container.appendChild(toast);
        setTimeout(() => toast.remove(), 4000);
    },

    showSection(sectionId) {
        document.querySelectorAll('.view-section').forEach(sec => sec.classList.remove('active'));
        document.getElementById(sectionId).classList.add('active');
    },

    checkAuth() {
        const token = localStorage.getItem('token');
        const role = localStorage.getItem('role');
        const name = localStorage.getItem('name');

        if (token && role) {
            this.state.user = { role, name };
            document.getElementById('nav-login').textContent = name;
            document.getElementById('nav-login').onclick = () => this.goToDashboard();
            
            document.getElementById('nav-dashboard-link').classList.remove('hidden');

            if (role === 'ADMIN') {
                document.getElementById('nav-ledger-link').classList.remove('hidden');
                document.getElementById('nav-invoice-link').classList.remove('hidden');
                this.refreshAdminData();
                this.showSection('admin-dashboard');
            } else {
                document.getElementById('nav-ledger-link').classList.add('hidden');
                document.getElementById('nav-invoice-link').classList.add('hidden');
                this.refreshCustomerData();
                this.showSection('customer-dashboard');
            }
        } else {
            document.getElementById('nav-dashboard-link').classList.add('hidden');
            document.getElementById('nav-ledger-link').classList.add('hidden');
            document.getElementById('nav-invoice-link').classList.add('hidden');
            document.getElementById('nav-login').textContent = 'Login';
            document.getElementById('nav-login').onclick = () => this.showSection('login-section');
            this.showSection('public-section');
        }
    },

    goToDashboard() {
        if (this.state.user?.role === 'ADMIN') this.showSection('admin-dashboard');
        else if (this.state.user?.role === 'CUSTOMER') this.showSection('customer-dashboard');
    },

    logout() {
        localStorage.clear();
        this.state.user = null;
        this.checkAuth();
        this.showToast('Logged out successfully');
    },

    toggleAuthMode() {
        this.state.isLoginMode = !this.state.isLoginMode;
        document.getElementById('auth-title').textContent = this.state.isLoginMode ? 'Welcome Back' : 'Create Account';
        document.getElementById('auth-subtitle').textContent = this.state.isLoginMode ? 'Log in to manage your rentals.' : 'Sign up to rent materials.';
        document.getElementById('auth-submit-btn').textContent = this.state.isLoginMode ? 'Login' : 'Register';
        document.getElementById('auth-switch-text').textContent = this.state.isLoginMode ? "Don't have an account?" : "Already have an account?";
        document.getElementById('auth-switch-text').nextElementSibling.textContent = this.state.isLoginMode ? "Sign up here" : "Login here";
        
        document.getElementById('register-fields').classList.toggle('hidden', this.state.isLoginMode);
        document.getElementById('register-confirm-field').classList.toggle('hidden', this.state.isLoginMode);
    },

    async handleAuth(e) {
        e.preventDefault();
        const email = document.getElementById('auth-email').value;
        const password = document.getElementById('auth-password').value;
        
        const submitBtn = document.getElementById('auth-submit-btn');
        const originalText = submitBtn.textContent;
        submitBtn.textContent = 'Processing...';
        submitBtn.disabled = true;

        try {
            if (this.state.isLoginMode) {
                const res = await api.login(email, password);
                this.saveAuthAndRedirect(res);
            } else {
                const name = document.getElementById('auth-name').value;
                const role = document.getElementById('auth-role').value;
                const confirmPassword = document.getElementById('auth-confirm-password').value;
                if (password !== confirmPassword) throw new Error("Passwords do not match");
                const res = await api.register(name, email, password, confirmPassword, role);
                this.showToast(res.message || (res.data && res.data.message) || "Registration successful! Please login.");
                this.toggleAuthMode();
                document.getElementById('auth-form').reset();
            }
        } catch (err) {
            this.showToast(err.message, 'error');
        } finally {
            submitBtn.textContent = originalText;
            submitBtn.disabled = false;
        }
    },

    saveAuthAndRedirect(res) {
        // The backend returns an ApiResponse where the payload is inside `res.data`
        const authData = res.data ? res.data : res;
        localStorage.setItem('token', authData.token);
        localStorage.setItem('role', authData.role);
        localStorage.setItem('name', authData.name);
        this.showToast(res.message || authData.message);
        document.getElementById('auth-form').reset();
        this.checkAuth();
    },

    async loadPublicStock() {
        const shopName = document.getElementById('shop-name-input').value;
        try {
            const res = await api.getPublicStock(shopName);
            const container = document.getElementById('public-stock-container');
            container.innerHTML = '';
            
            if (res.data && res.data.length > 0) {
                const product = res.data[0]; // Assume first product record holds the shop's aggregate stock
                this.state.products = res.data;
                const items = [
                    { name: 'Patree', qty: parseInt(product.patree, 10) || 0 },
                    { name: 'Bally', qty: parseInt(product.bally, 10) || 0 },
                    { name: 'Chahali', qty: parseInt(product.chahali, 10) || 0 },
                    { name: 'Phrma', qty: parseInt(product.phrma, 10) || 0 }
                ];

                items.forEach(item => {
                    container.innerHTML += `
                        <div class="card stock-item">
                            <h3>${item.name}</h3>
                            <div class="qty">${item.qty}</div>
                            <p>Available in stock</p>
                        </div>
                    `;
                });
            } else {
                container.innerHTML = '<p>No stock data found for this shop.</p>';
            }
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    async refreshCustomerData() {
        try {
            const [reqRes, notifRes, dashRes] = await Promise.all([
                api.getMyRequests().catch(e => ({ data: [] })),
                api.getCustomerNotifications().catch(e => ({ data: [] })),
                api.getCustomerDashboard().catch(e => ({ data: { recentInvoices: [] } }))
            ]);

            const tbody = document.getElementById('customer-requests-table');
            tbody.innerHTML = (reqRes.data || []).map(r => `
                <tr>
                    <td>#${r.id}</td>
                    <td>${r.neededDate}</td>
                    <td><span class="badge badge-${r.status.toLowerCase()}">${r.status}</span></td>
                    <td>${r.requestedPatree}/${r.requestedBally}/${r.requestedChahali}/${r.requestedPhrma}</td>
                </tr>
            `).join('');

            const ul = document.getElementById('customer-notifications');
            ul.innerHTML = (notifRes.data || []).map(n => `<li>${n.message} <br><small>${new Date(n.createdAt).toLocaleString()}</small></li>`).join('');

            const invoices = dashRes.data?.recentInvoices || [];
            const invTbody = document.getElementById('customer-invoices-table');
            if (invTbody) {
                invTbody.innerHTML = invoices.map(i => {
                    const total = i.totalPrice !== undefined && i.totalPrice !== null ? i.totalPrice : '-';
                    const paid = i.amountPaid !== undefined && i.amountPaid !== null ? i.amountPaid : '-';
                    const bal = i.balanceAmount !== undefined && i.balanceAmount !== null ? i.balanceAmount : '-';
                    return `
                    <tr>
                        <td>#${i.id}</td>
                        <td>${i.startingDate || '-'}</td>
                        <td>${i.localDate || '-'}</td>
                        <td>${i.totalDays || '-'}</td>
                        <td>₹${total}</td>
                        <td>₹${paid}</td>
                        <td>₹${bal}</td>
                        <td><span class="badge badge-${(i.paymentStatus || 'PENDING').toLowerCase()}">${i.paymentStatus || 'PENDING'}</span></td>
                    </tr>
                    `;
                }).join('');
            }
        } catch (err) {
            console.error(err);
        }
    },

    async submitRentalRequest(e) {
        e.preventDefault();
        const data = {
            name: document.getElementById('req-name').value,
            fatherName: document.getElementById('req-father').value,
            phone: document.getElementById('req-phone').value,
            address: document.getElementById('req-address').value,
            neededDate: document.getElementById('req-date').value,
            requestedPatree: parseInt(document.getElementById('req-patree').value, 10) || 0,
            requestedBally: parseInt(document.getElementById('req-bally').value, 10) || 0,
            requestedChahali: parseInt(document.getElementById('req-chahali').value, 10) || 0,
            requestedPhrma: parseInt(document.getElementById('req-phrma').value, 10) || 0
        };

        try {
            await api.createRentalRequest(data);
            this.showToast("Request submitted successfully!");
            document.getElementById('rental-request-form').reset();
            this.refreshCustomerData();
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    async refreshAdminData() {
        try {
            const setRes = await api.getSettings();
            if (setRes.data) {
                document.getElementById('set-shop-name').value = setRes.data.shopName || '';
                document.getElementById('set-admin-name').value = setRes.data.adminName || '';
                document.getElementById('set-admin-phone').value = setRes.data.adminPhone || '';
                document.getElementById('set-admin-email').value = setRes.data.adminNotificationEmail || '';
                document.getElementById('set-admin-address').value = setRes.data.adminAddress || '';
            }

            const notifRes = await api.getAdminNotifications();
            document.getElementById('admin-notifications').innerHTML = notifRes.data.map(n => `<li>${n.message} <br><small>${new Date(n.createdAt).toLocaleString()}</small></li>`).join('');

            const pendingRes = await api.getPendingRequests();
            document.getElementById('admin-pending-table').innerHTML = pendingRes.data.map(r => `
                <tr>
                    <td>${r.name}</td>
                    <td>${r.phone}</td>
                    <td>${r.neededDate}</td>
                    <td>${r.requestedPatree}/${r.requestedBally}/${r.requestedChahali}/${r.requestedPhrma}</td>
                    <td>
                        <button class="btn btn-primary" onclick="app.openDeliverModal(${r.id})">Deliver</button>
                    </td>
                </tr>
            `).join('');

            const [allReqRes, invRes, retBillsRes, statsRes] = await Promise.all([
                api.getAllRequests().catch(e => ({ data: [] })),
                api.getAllInvoices().catch(e => ({ data: [] })),
                api.getAllReturnBills().catch(e => ({ data: [] })),
                api.getStats().catch(e => ({ data: {} }))
            ]);

            this.state.allRequests = allReqRes.data || [];
            this.state.invoices = invRes.data || [];
            this.state.allReturnBills = retBillsRes.data || [];
            this.state.stats = statsRes.data || {};
            
            this.renderProductDataTable(this.state.allRequests);
            
            // Populate the generate bill dropdown (active rentals where localDate is not set)
            const activeRentals = this.state.invoices.filter(i => !i.localDate);
            const select = document.getElementById('man-invoice-select');
            if (select) {
                select.innerHTML = '<option value="">-- Select an active rental --</option>' + 
                    activeRentals.map(i => `<option value="${i.id}">#${i.id} - ${i.customerEntity?.name || 'Unknown'} (Started: ${i.startingDate})</option>`).join('');
            }

            document.getElementById('admin-invoices-table').innerHTML = this.state.invoices.map(i => {
                const bal = i.balanceAmount !== undefined ? i.balanceAmount : '-';
                const total = i.totalPrice !== undefined ? i.totalPrice : '-';
                
                let itemsRented;
                if (i.localDate && (i.rentedPatree === 0 && i.rentedBally === 0 && i.rentedChahali === 0 && i.rentedPhrma === 0)) {
                    itemsRented = `<span class="badge" style="background:#10b981; color:white; font-size:12px;">All products returned</span>`;
                } else {
                    itemsRented = `${i.rentedPatree||0}/${i.rentedBally||0}/${i.rentedChahali||0}/${i.rentedPhrma||0}`;
                }
                
                return `
                <tr>
                    <td data-label="ID">#${i.id}</td>
                    <td data-label="Customer">${i.customerEntity?.name || 'Unknown'}</td>
                    <td data-label="Items Rented">${itemsRented}</td>
                    <td data-label="Start Date">${i.startingDate || '-'}</td>
                    <td data-label="Return Date">${i.localDate || '-'}</td>
                    <td data-label="Total Days/Price">${i.totalDays || 0} Days / ₹${total}</td>
                    <td data-label="Status / Bal"><span class="badge badge-${i.paymentStatus?.toLowerCase()}">${i.paymentStatus || 'PENDING'}</span><br>Bal: ₹${bal}</td>
                    <td data-label="Actions" style="display:flex;gap:5px;">
                        <button class="btn btn-primary" onclick="app.openCustomerProfile(${i.id})"><i class="fa-solid fa-address-card"></i> Open Ledger</button>
                    </td>
                </tr>
            `}).join('');
        } catch (err) {
            console.error(err);
        }
    },

    renderProductDataTable(data) {
        const tbody = document.getElementById('admin-product-data-table');
        if (!tbody) return;
        if (data.length === 0) {
            tbody.innerHTML = `<tr><td colspan="8" style="text-align:center;">No records found.</td></tr>`;
            return;
        }
        tbody.innerHTML = data.map(r => {
            let returnStatus = '<span style="color:#64748b;">Not Delivered</span>';
            
            if (r.status === 'DELIVERED' && r.invoiceEntity) {
                const inv = r.invoiceEntity;
                if (inv.localDate) {
                    returnStatus = '<span class="badge" style="background:#10b981; color:white;">Product Return All</span>';
                } else {
                    const reqP = r.requestedPatree || 0, curP = inv.rentedPatree || 0;
                    const reqB = r.requestedBally || 0, curB = inv.rentedBally || 0;
                    const reqC = r.requestedChahali || 0, curC = inv.rentedChahali || 0;
                    const reqPh = r.requestedPhrma || 0, curPh = inv.rentedPhrma || 0;
                    
                    const retP = reqP - curP;
                    const retB = reqB - curB;
                    const retC = reqC - curC;
                    const retPh = reqPh - curPh;
                    
                    if (retP > 0 || retB > 0 || retC > 0 || retPh > 0) {
                        let txt = [];
                        if (retP > 0) txt.push(`P:${retP}`);
                        if (retB > 0) txt.push(`B:${retB}`);
                        if (retC > 0) txt.push(`C:${retC}`);
                        if (retPh > 0) txt.push(`Ph:${retPh}`);
                        
                        let dateStr = "";
                        if (this.state.allReturnBills) {
                            const rb = this.state.allReturnBills.filter(b => b.invoiceEntity?.id === inv.id);
                            if (rb.length > 0) {
                                rb.sort((a,b) => new Date(b.returnDate) - new Date(a.returnDate));
                                dateStr = ` on ${rb[0].returnDate}`;
                            }
                        }
                        
                        returnStatus = `<span style="color:#f59e0b; font-size:12px;"><strong>Partial Return${dateStr}:</strong> ${txt.join(', ')}<br><strong>Remaining:</strong> P:${curP}, B:${curB}, C:${curC}, Ph:${curPh}</span>`;
                    } else {
                        returnStatus = '<span style="color:#ef4444;">No Returns Yet</span>';
                    }
                }
            }

            return `
            <tr>
                <td data-label="Req ID">#${r.id}</td>
                <td data-label="Customer Name">${r.name}</td>
                <td data-label="Phone">${r.phone}</td>
                <td data-label="Address">${r.address || '-'}</td>
                <td data-label="Needed Date">${r.neededDate}</td>
                <td data-label="Items Requested">${r.requestedPatree}/${r.requestedBally}/${r.requestedChahali}/${r.requestedPhrma}</td>
                <td data-label="Status"><span class="badge badge-${r.status.toLowerCase()}">${r.status}</span></td>
                <td data-label="Return Status">${returnStatus}</td>
            </tr>
            `;
        }).join('');
    },

    filterProductData() {
        const query = document.getElementById('product-search-input').value.toLowerCase();
        if (!this.state.allRequests) return;
        
        const filtered = this.state.allRequests.filter(r => 
            (r.name && r.name.toLowerCase().includes(query)) ||
            (r.phone && r.phone.toLowerCase().includes(query))
        );
        this.renderProductDataTable(filtered);
    },

    async submitAddProduct(e) {
        e.preventDefault();
        const data = {
            productName: document.getElementById('prod-name').value,
            totalPrice: 0, // No longer used directly for calculating invoices
            patree: document.getElementById('prod-patree').value,
            bally: document.getElementById('prod-bally').value,
            chahali: document.getElementById('prod-chahali').value,
            phrma: document.getElementById('prod-phrma').value
        };

        try {
            await api.addProduct(data);
            this.showToast("Product / Stock added successfully!");
            document.getElementById('add-product-form').reset();
            // Also refresh public stock if it matches the current shop
            if (document.getElementById('shop-name-input').value === data.productName) {
                this.loadPublicStock();
            }
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    async submitShopSettings(e) {
        e.preventDefault();
        const data = {
            shopName: document.getElementById('set-shop-name').value,
            adminName: document.getElementById('set-admin-name').value,
            adminPhone: document.getElementById('set-admin-phone').value,
            adminNotificationEmail: document.getElementById('set-admin-email').value,
            adminAddress: document.getElementById('set-admin-address').value
        };
        try {
            await api.updateSettings(data);
            this.showToast("Shop Details updated successfully!");
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    autoFillInvoiceDetails() {
        const invId = document.getElementById('man-invoice-select').value;
        if (!invId) {
            document.getElementById('man-customer-details').style.display = 'none';
            document.getElementById('btn-process-return').disabled = true;
            document.getElementById('manual-invoice-form').reset();
            document.getElementById('man-calc-price').textContent = '₹0';
            document.getElementById('man-calc-days').textContent = '0';
            return;
        }

        const invoice = this.state.invoices.find(i => i.id == invId);
        if (invoice) {
            document.getElementById('man-customer-details').style.display = 'block';
            document.getElementById('btn-process-return').disabled = false;

            let phone = invoice.customerEntity?.phone;
            let address = invoice.customerEntity?.address;

            if (!phone || phone.trim() === '') {
                const req = this.state.allRequests?.find(r => r.customerEntity?.id === invoice.customerEntity?.id && r.phone);
                if (req) {
                    phone = req.phone;
                    address = req.address || address;
                }
            }
            
            phone = phone || 'N/A';
            address = address || 'N/A';

            document.getElementById('man-cust-phone').textContent = phone;
            document.getElementById('man-cust-address').textContent = address;
            document.getElementById('man-start-date').textContent = invoice.startingDate || 'N/A';
            
            // Set current stock
            const p = invoice.rentedPatree || 0;
            const b = invoice.rentedBally || 0;
            const c = invoice.rentedChahali || 0;
            const ph = invoice.rentedPhrma || 0;

            document.getElementById('curr-patree').textContent = p;
            document.getElementById('curr-bally').textContent = b;
            document.getElementById('curr-chahali').textContent = c;
            document.getElementById('curr-phrma').textContent = ph;

            // Set max text and input bounds
            document.getElementById('max-patree').textContent = p;
            document.getElementById('man-patree').max = p;
            
            document.getElementById('max-bally').textContent = b;
            document.getElementById('man-bally').max = b;
            
            document.getElementById('max-chahali').textContent = c;
            document.getElementById('man-chahali').max = c;
            
            document.getElementById('max-phrma').textContent = ph;
            document.getElementById('man-phrma').max = ph;
            
            // Reset return inputs to 0
            document.getElementById('man-patree').value = 0;
            document.getElementById('man-bally').value = 0;
            document.getElementById('man-chahali').value = 0;
            document.getElementById('man-phrma').value = 0;

            // Default return date to today
            document.getElementById('man-return-date').value = new Date().toISOString().split('T')[0];
            this.calculateManualPrice();
        }
    },

    calculateManualPrice() {
        const startStr = document.getElementById('man-start-date').textContent;
        const endStr = document.getElementById('man-return-date').value;
        
        let totalDays = 1; // Default minimum 1 day
        if (startStr && startStr !== 'N/A' && endStr) {
            const startDate = new Date(startStr);
            const endDate = new Date(endStr);
            const diffTime = endDate - startDate;
            const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
            totalDays = diffDays < 1 ? 1 : diffDays;
        }

        document.getElementById('man-calc-days').textContent = totalDays;

        const patree = parseFloat(document.getElementById('man-patree').value) || 0;
        const bally = parseFloat(document.getElementById('man-bally').value) || 0;
        const chahali = parseFloat(document.getElementById('man-chahali').value) || 0;
        const phrma = parseFloat(document.getElementById('man-phrma').value) || 0;

        const costPerDay = (patree * 0.60) + (bally * 10) + (chahali * 8) + (phrma * 20);
        const totalPrice = costPerDay * totalDays;
        document.getElementById('man-calc-price').textContent = '₹' + totalPrice.toFixed(2);
    },

    async submitManualInvoice(e) {
        e.preventDefault();
        const invId = document.getElementById('man-invoice-select').value;
        const end = document.getElementById('man-return-date').value;

        if (!invId) {
            this.showToast("Please select a rental to process.", "error");
            return;
        }

        if (!end) {
            this.showToast("Return date is required to generate the final bill.", "error");
            return;
        }

        const data = {
            returnDate: end,
            returnedPatree: parseFloat(document.getElementById('man-patree').value) || 0,
            returnedBally: parseFloat(document.getElementById('man-bally').value) || 0,
            returnedChahali: parseFloat(document.getElementById('man-chahali').value) || 0,
            returnedPhrma: parseFloat(document.getElementById('man-phrma').value) || 0
        };

        try {
            await api.processReturn(invId, data);
            this.showToast("Invoice saved and bill generated successfully!");
            document.getElementById('manual-invoice-form').reset();
            this.calculateManualPrice();
            this.showSection('admin-ledger-section');
            this.refreshAdminData();
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    openModal(id) {
        document.getElementById(id).classList.add('active');
    },

    closeModal(id) {
        document.getElementById(id).classList.remove('active');
    },

    async viewBills(invoiceId) {
        try {
            const invoice = this.state.invoices.find(i => i.id === invoiceId);
            const customerName = invoice?.customerEntity?.name || 'Unknown';
            const titleEl = document.getElementById('bills-modal-title');
            if (titleEl) {
                titleEl.innerHTML = `<i class="fa-solid fa-file-invoice"></i> Return Bills - ${customerName}`;
            }
            
            const res = await api.getReturnBills(invoiceId);
            const tbody = document.getElementById('bills-table-body');
            
            if (res.data && res.data.length > 0) {
                tbody.innerHTML = res.data.map(b => `
                    <tr>
                        <td>#${b.id}</td>
                        <td>${b.returnDate}</td>
                        <td>${b.returnedPatree}/${b.returnedBally}/${b.returnedChahali}/${b.returnedPhrma}</td>
                        <td>${b.billingDays}</td>
                        <td>₹${b.billAmount}</td>
                        <td>${new Date(b.createdAt).toLocaleString()}</td>
                    </tr>
                `).join('');
            } else {
                tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;">No return bills generated yet.</td></tr>`;
            }
            
            this.openModal('bills-modal');
        } catch (err) {
            this.showToast(err.message || 'Could not fetch return bills', 'error');
        }
    },

    openCustomerProfile(invoiceId) {
        const invoice = this.state.invoices.find(i => i.id === invoiceId);
        if (!invoice) return;
        
        let phone = invoice.customerEntity?.phone;
        let address = invoice.customerEntity?.address;

        if (!phone || phone.trim() === '') {
            // fallback to any request made by this customer
            const req = this.state.allRequests?.find(r => r.customerEntity?.id === invoice.customerEntity?.id && r.phone);
            if (req) {
                phone = req.phone;
                address = req.address || address;
            }
        }
        
        phone = phone || 'N/A';
        address = address || 'N/A';

        document.getElementById('profile-name').textContent = invoice.customerEntity?.name || 'Unknown';
        document.getElementById('profile-phone').innerHTML = `<i class="fa-solid fa-phone"></i> Phone: ${phone}`;
        document.getElementById('profile-address').innerHTML = `<i class="fa-solid fa-location-dot"></i> Address: ${address}`;
        document.getElementById('profile-start').textContent = invoice.startingDate || 'N/A';
        
        document.getElementById('profile-patree').textContent = invoice.rentedPatree || 0;
        document.getElementById('profile-bally').textContent = invoice.rentedBally || 0;
        document.getElementById('profile-chahali').textContent = invoice.rentedChahali || 0;
        document.getElementById('profile-phrma').textContent = invoice.rentedPhrma || 0;

        // Populate left panel of manual invoice internally for return logic compatibility
        document.getElementById('man-invoice-select').value = invoice.id;
        this.autoFillInvoiceDetails(); // ensures active context matches
        
        document.getElementById('profile-return-btn').onclick = () => {
            // Re-use the existing manual return section logic by navigating to it
            this.showSection('admin-manual-invoice-section');
            this.showToast("Select return quantities below and click Save Invoice.");
        };
        
        document.getElementById('profile-bills-btn').onclick = () => this.viewBills(invoice.id);
        document.getElementById('profile-pay-btn').onclick = () => this.openPaymentModal(invoice.id);

        this.showSection('customer-profile-section');
    },

    async openDeliverModal(reqId) {
        this.state.currentRequest = reqId;
        try {
            const pRes = await api.getProducts();
            const select = document.getElementById('deliver-product-id');
            select.innerHTML = pRes.data.map(p => `<option value="${p.id}">${p.productName} (ID: ${p.id})</option>`).join('');
            this.openModal('deliver-modal');
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    async submitDelivery(e) {
        e.preventDefault();
        const pId = document.getElementById('deliver-product-id').value;
        try {
            await api.deliverRequest(this.state.currentRequest, pId);
            this.showToast("Items delivered & invoice created!");
            this.closeModal('deliver-modal');
            this.refreshAdminData();
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    openReturnModal(invId, startDate) {
        this.state.currentInvoice = invId;
        document.getElementById('return-start-date').value = startDate !== 'null' ? startDate : '';
        document.getElementById('return-end-date').value = '';
        this.openModal('return-modal');
    },

    async submitReturnDate(e) {
        e.preventDefault();
        const localDate = document.getElementById('return-end-date').value;
        // In our API, InvoiceEntity payload expects startingDate, localDate. We only send localDate and backend calculates totalDays
        try {
            const inv = await api.request(`/invoices/${this.state.currentInvoice}`);
            const data = inv.data;
            data.localDate = localDate;
            await api.updateInvoiceReturnDate(this.state.currentInvoice, localDate);
            this.showToast("Return date & invoice calculated!");
            this.closeModal('return-modal');
            this.refreshAdminData();
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    },

    openPaymentModal(invId) {
        this.state.currentInvoice = invId;
        document.getElementById('payment-form').reset();
        this.openModal('payment-modal');
    },

    async submitPayment(e) {
        e.preventDefault();
        const data = {
            amountPaid: parseFloat(document.getElementById('pay-amount').value),
            mode: document.getElementById('pay-mode').value,
            status: document.getElementById('pay-status').value
        };
        try {
            await api.updatePayment(this.state.currentInvoice, data);
            this.showToast("Payment updated successfully!");
            this.closeModal('payment-modal');
            this.refreshAdminData();
        } catch (err) {
            this.showToast(err.message, 'error');
        }
    }
};

window.onload = () => app.init();
