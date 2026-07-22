package com.adi.ShreeBalaJiSettringHouseApp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
public class RentalRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Linked automatically from the logged-in customer, not sent by the client
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private CustomerEntity customerEntity;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @NotBlank(message = "Father's name is required")
    private String fatherName;

    @NotNull(message = "Needed date is required")
    private LocalDate neededDate;

    private LocalTime neededTime;

    private Double requestedPatree = 0.0;
    private Double requestedBally = 0.0;
    private Double requestedChahali = 0.0;
    private Double requestedPhrma = 0.0;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    // Filled in once admin marks the request delivered
    @OneToOne
    @JoinColumn(name = "invoice_id")
    private InvoiceEntity invoiceEntity;

    private LocalDateTime createdAt;

    public RentalRequestEntity() {
        this.createdAt = LocalDateTime.now();
        this.status = RequestStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CustomerEntity getCustomerEntity() {
        return customerEntity;
    }

    public void setCustomerEntity(CustomerEntity customerEntity) {
        this.customerEntity = customerEntity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public LocalDate getNeededDate() {
        return neededDate;
    }

    public void setNeededDate(LocalDate neededDate) {
        this.neededDate = neededDate;
    }

    public LocalTime getNeededTime() {
        return neededTime;
    }

    public void setNeededTime(LocalTime neededTime) {
        this.neededTime = neededTime;
    }

    public Double getRequestedPatree() {
        return requestedPatree;
    }

    public void setRequestedPatree(Double requestedPatree) {
        this.requestedPatree = requestedPatree;
    }

    public Double getRequestedBally() {
        return requestedBally;
    }

    public void setRequestedBally(Double requestedBally) {
        this.requestedBally = requestedBally;
    }

    public Double getRequestedChahali() {
        return requestedChahali;
    }

    public void setRequestedChahali(Double requestedChahali) {
        this.requestedChahali = requestedChahali;
    }

    public Double getRequestedPhrma() {
        return requestedPhrma;
    }

    public void setRequestedPhrma(Double requestedPhrma) {
        this.requestedPhrma = requestedPhrma;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public InvoiceEntity getInvoiceEntity() {
        return invoiceEntity;
    }

    public void setInvoiceEntity(InvoiceEntity invoiceEntity) {
        this.invoiceEntity = invoiceEntity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
