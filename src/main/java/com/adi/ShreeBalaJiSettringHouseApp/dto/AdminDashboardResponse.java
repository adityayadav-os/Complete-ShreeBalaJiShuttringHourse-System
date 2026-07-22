package com.adi.ShreeBalaJiSettringHouseApp.dto;

import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;

import java.util.List;

public class AdminDashboardResponse {
    private long totalCustomers;
    private long totalProducts;
    private long totalPendingRequests;
    private long totalInvoices;
    private List<RentalRequestEntity> recentRequests;

    public AdminDashboardResponse() {}

    public AdminDashboardResponse(long totalCustomers, long totalProducts, long totalPendingRequests, long totalInvoices, List<RentalRequestEntity> recentRequests) {
        this.totalCustomers = totalCustomers;
        this.totalProducts = totalProducts;
        this.totalPendingRequests = totalPendingRequests;
        this.totalInvoices = totalInvoices;
        this.recentRequests = recentRequests;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalPendingRequests() {
        return totalPendingRequests;
    }

    public void setTotalPendingRequests(long totalPendingRequests) {
        this.totalPendingRequests = totalPendingRequests;
    }

    public long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public List<RentalRequestEntity> getRecentRequests() {
        return recentRequests;
    }

    public void setRecentRequests(List<RentalRequestEntity> recentRequests) {
        this.recentRequests = recentRequests;
    }
}
