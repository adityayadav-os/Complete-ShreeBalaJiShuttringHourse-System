package com.adi.ShreeBalaJiSettringHouseApp.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
public class InvoiceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private CustomerEntity customerEntity;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity productEntity;

    private LocalDate startingDate;
    private LocalDate localDate;
    private Long totalDays;
    private Double totalPrice;
    
    // Rented quantities
    private Double rentedPatree;
    private Double rentedBally;
    private Double rentedChahali;
    private Double rentedPhrma;

    private LocalDateTime createdAt;

    // Payment tracking - set by admin once customer pays (fully or partially)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    private Double amountPaid;

    private String paymentMode;
    private Double balanceAmount;


    public InvoiceEntity(){
        this.createdAt=LocalDateTime.now();
        this.paymentStatus = PaymentStatus.PENDING;
        this.amountPaid = 0.0;
        this.balanceAmount = 0.0;
    }


    public void calculateTotalDays(){
        if(startingDate!=null && localDate!=null){
            long days = ChronoUnit.DAYS.between(startingDate,localDate);
            this.totalDays = days < 1 ? 1L : days;
        }
    }


    public void calculateTotalPrice(){
        if(totalDays!=null){
            double patreeQty = rentedPatree != null ? rentedPatree : 0.0;
            double ballyQty = rentedBally != null ? rentedBally : 0.0;
            double chahaliQty = rentedChahali != null ? rentedChahali : 0.0;
            double phrmaQty = rentedPhrma != null ? rentedPhrma : 0.0;

            // Rates: Patree 60 per 100 (=0.6 each), Bally 10 each, Chahali 8 each, Phrma 20 each
            double dailyPrice = (patreeQty * 0.6) + (ballyQty * 10) + (chahaliQty * 8) + (phrmaQty * 20);
            
            this.totalPrice = dailyPrice * totalDays;
        }
    }

    public InvoiceEntity(Long id, CustomerEntity customerEntity, ProductEntity productEntity, LocalDate startingDate, LocalDate localDate, Long totalDays, Double totalPrice) {
        this.id = id;
        this.customerEntity = customerEntity;
        this.productEntity = productEntity;
        this.startingDate = startingDate;
        this.localDate = localDate;
        this.totalDays = totalDays;
        this.totalPrice = totalPrice;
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

    public ProductEntity getProductEntity() {
        return productEntity;
    }

    public void setProductEntity(ProductEntity productEntity) {
        this.productEntity = productEntity;
        calculateTotalDays();
    }

    public LocalDate getStartingDate() {
        return startingDate;
    }


    public void setStartingDate(LocalDate startingDate) {
        this.startingDate = startingDate;
        calculateTotalDays();
    }

    public LocalDate getLocalDate() {
        return localDate;
    }
    public void setLocalDate(LocalDate localDate) {
        this.localDate = localDate;
        calculateTotalDays();
    }

    public Long getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(Long totalDays) {
        this.totalDays = totalDays;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(Double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public Double getBalanceAmount() {
        return balanceAmount;
    }

    public void setBalanceAmount(Double balanceAmount) {
        this.balanceAmount = balanceAmount;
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
}
