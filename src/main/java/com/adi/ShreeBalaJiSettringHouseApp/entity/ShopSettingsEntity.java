package com.adi.ShreeBalaJiSettringHouseApp.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ShopSettingsEntity {

    // Always a single row with id = 1
    @Id
    private Long id = 1L;

    private String shopName;
    private String adminName;
    private String adminPhone;
    private String adminAddress;
    private String adminNotificationEmail;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getAdminPhone() {
        return adminPhone;
    }

    public void setAdminPhone(String adminPhone) {
        this.adminPhone = adminPhone;
    }

    public String getAdminNotificationEmail() {
        return adminNotificationEmail;
    }

    public void setAdminNotificationEmail(String adminNotificationEmail) {
        this.adminNotificationEmail = adminNotificationEmail;
    }

    public String getAdminAddress() {
        return adminAddress;
    }

    public void setAdminAddress(String adminAddress) {
        this.adminAddress = adminAddress;
    }
}
