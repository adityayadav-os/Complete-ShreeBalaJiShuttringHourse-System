package com.adi.ShreeBalaJiSettringHouseApp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String productName;

    // Stock quantities for each shuttering material type (kept as String,
    // same as the rest of the app expects - parsed to double where needed)
    private String patree;
    private String bally;
    private String chahali;
    private String phrma;

    // Rental rate per day, used in InvoiceEntity.calculateTotalPrice()
    // (totalPrice = product.totalPrice * totalDays)
    private Double totalPrice;

    private LocalDateTime createdAt;

    public ProductEntity() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getPatree() {
        return patree;
    }

    public void setPatree(String patree) {
        this.patree = patree;
    }

    public String getBally() {
        return bally;
    }

    public void setBally(String bally) {
        this.bally = bally;
    }

    public String getChahali() {
        return chahali;
    }

    public void setChahali(String chahali) {
        this.chahali = chahali;
    }

    public String getPhrma() {
        return phrma;
    }

    public void setPhrma(String phrma) {
        this.phrma = phrma;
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
}
