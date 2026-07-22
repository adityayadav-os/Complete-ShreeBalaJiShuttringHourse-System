package com.adi.ShreeBalaJiSettringHouseApp.dto;

import jakarta.validation.constraints.NotNull;

public class PaymentUpdateRequest {

    @NotNull(message = "Amount paid is required")
    private Double amountPaid;

    // "PENDING" | "PARTIAL" | "PAID"
    private String status;
    
    // "CASH" | "ONLINE"
    private String mode;

    public Double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(Double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}
