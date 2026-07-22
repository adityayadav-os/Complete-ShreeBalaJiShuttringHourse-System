package com.adi.ShreeBalaJiSettringHouseApp.dto;

import java.time.LocalDate;

public class ManualInvoiceRequest {
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    
    private Double rentedPatree = 0.0;
    private Double rentedBally = 0.0;
    private Double rentedChahali = 0.0;
    private Double rentedPhrma = 0.0;
    
    private LocalDate startingDate;
    private LocalDate returnDate;

    // Getters and Setters
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public Double getRentedPatree() {
        return rentedPatree;
    }

    public void setRentedPatree(Double rentedPatree) {
        this.rentedPatree = rentedPatree;
    }

    public Double getRentedBally() {
        return rentedBally;
    }

    public void setRentedBally(Double rentedBally) {
        this.rentedBally = rentedBally;
    }

    public Double getRentedChahali() {
        return rentedChahali;
    }

    public void setRentedChahali(Double rentedChahali) {
        this.rentedChahali = rentedChahali;
    }

    public Double getRentedPhrma() {
        return rentedPhrma;
    }

    public void setRentedPhrma(Double rentedPhrma) {
        this.rentedPhrma = rentedPhrma;
    }

    public LocalDate getStartingDate() {
        return startingDate;
    }

    public void setStartingDate(LocalDate startingDate) {
        this.startingDate = startingDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
}
