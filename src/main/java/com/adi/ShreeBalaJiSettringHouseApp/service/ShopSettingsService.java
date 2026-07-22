package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.entity.ShopSettingsEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ShopSettingsRepo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ShopSettingsService {

    @Autowired
    private ShopSettingsRepo shopSettingsRepo;

    // Only used ONCE to seed the very first row when the app starts with an empty DB.
    // After that, everything is changed via GET/PUT /api/settings - no properties edit needed.
    @Value("${shop.name}")
    private String defaultShopName;

    @Value("${admin.notification.email}")
    private String defaultAdminEmail;

    @Value("${admin.name}")
    private String defaultAdminName;

    @Value("${admin.phone}")
    private String defaultAdminPhone;

    @PostConstruct
    public void seedDefaultsIfMissing() {
        if (shopSettingsRepo.findById(1L).isEmpty()) {
            ShopSettingsEntity settings = new ShopSettingsEntity();
            settings.setId(1L);
            settings.setShopName(defaultShopName);
            settings.setAdminName(defaultAdminName);
            settings.setAdminPhone(defaultAdminPhone);
            settings.setAdminNotificationEmail(defaultAdminEmail);
            shopSettingsRepo.save(settings);
        }
    }

    public ShopSettingsEntity getSettings() {
        return shopSettingsRepo.findById(1L)
                .orElseThrow(() -> new ResourceNotFoundException("Shop settings not configured yet"));
    }

    public ShopSettingsEntity updateSettings(ShopSettingsEntity update) {
        ShopSettingsEntity settings = getSettings();
        settings.setShopName(update.getShopName());
        settings.setAdminName(update.getAdminName());
        settings.setAdminPhone(update.getAdminPhone());
        settings.setAdminAddress(update.getAdminAddress());
        settings.setAdminNotificationEmail(update.getAdminNotificationEmail());
        return shopSettingsRepo.save(settings);
    }
}
