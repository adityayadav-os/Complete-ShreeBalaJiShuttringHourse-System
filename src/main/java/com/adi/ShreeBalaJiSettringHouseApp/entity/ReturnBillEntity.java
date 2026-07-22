package com.adi.ShreeBalaJiSettringHouseApp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class ReturnBillEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    @JsonIgnore
    private InvoiceEntity invoiceEntity;

    private LocalDate returnDate;
    
    private Double returnedPatree = 0.0;
    private Double returnedBally = 0.0;
    private Double returnedChahali = 0.0;
    private Double returnedPhrma = 0.0;

    private Long billingDays;
    private Double billAmount = 0.0;

    private LocalDateTime createdAt;

    public ReturnBillEntity() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InvoiceEntity getInvoiceEntity() {
        return invoiceEntity;
    }

    public void setInvoiceEntity(InvoiceEntity invoiceEntity) {
        this.invoiceEntity = invoiceEntity;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public Double getReturnedPatree() {
        return returnedPatree;
    }

    public void setReturnedPatree(Double returnedPatree) {
        this.returnedPatree = returnedPatree;
    }

    public Double getReturnedBally() {
        return returnedBally;
    }

    public void setReturnedBally(Double returnedBally) {
        this.returnedBally = returnedBally;
    }

    public Double getReturnedChahali() {
        return returnedChahali;
    }

    public void setReturnedChahali(Double returnedChahali) {
        this.returnedChahali = returnedChahali;
    }

    public Double getReturnedPhrma() {
        return returnedPhrma;
    }

    public void setReturnedPhrma(Double returnedPhrma) {
        this.returnedPhrma = returnedPhrma;
    }

    public Long getBillingDays() {
        return billingDays;
    }

    public void setBillingDays(Long billingDays) {
        this.billingDays = billingDays;
    }

    public Double getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(Double billAmount) {
        this.billAmount = billAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
