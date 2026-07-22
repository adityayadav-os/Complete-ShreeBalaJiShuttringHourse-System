package com.adi.ShreeBalaJiSettringHouseApp.dto;

import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;

import java.util.List;

public class CustomerDashboardResponse {
    private long totalMyRequests;
    private long totalPendingRequests;
    private long totalApprovedRequests;
    private double totalSpent;
    private List<InvoiceEntity> recentInvoices;
    private List<RentalRequestEntity> recentRequests;

    public CustomerDashboardResponse() {}

    public CustomerDashboardResponse(long totalMyRequests, long totalPendingRequests, long totalApprovedRequests, double totalSpent, List<InvoiceEntity> recentInvoices, List<RentalRequestEntity> recentRequests) {
        this.totalMyRequests = totalMyRequests;
        this.totalPendingRequests = totalPendingRequests;
        this.totalApprovedRequests = totalApprovedRequests;
        this.totalSpent = totalSpent;
        this.recentInvoices = recentInvoices;
        this.recentRequests = recentRequests;
    }

    public long getTotalMyRequests() {
        return totalMyRequests;
    }

    public void setTotalMyRequests(long totalMyRequests) {
        this.totalMyRequests = totalMyRequests;
    }

    public long getTotalPendingRequests() {
        return totalPendingRequests;
    }

    public void setTotalPendingRequests(long totalPendingRequests) {
        this.totalPendingRequests = totalPendingRequests;
    }

    public long getTotalApprovedRequests() {
        return totalApprovedRequests;
    }

    public void setTotalApprovedRequests(long totalApprovedRequests) {
        this.totalApprovedRequests = totalApprovedRequests;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public List<InvoiceEntity> getRecentInvoices() {
        return recentInvoices;
    }

    public void setRecentInvoices(List<InvoiceEntity> recentInvoices) {
        this.recentInvoices = recentInvoices;
    }

    public List<RentalRequestEntity> getRecentRequests() {
        return recentRequests;
    }

    public void setRecentRequests(List<RentalRequestEntity> recentRequests) {
        this.recentRequests = recentRequests;
    }
}
