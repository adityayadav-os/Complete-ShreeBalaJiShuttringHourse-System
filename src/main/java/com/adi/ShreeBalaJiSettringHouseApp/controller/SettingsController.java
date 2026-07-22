package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ShopSettingsEntity;
import com.adi.ShreeBalaJiSettringHouseApp.service.ShopSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private ShopSettingsService shopSettingsService;

    // Public - so the customer app can show the current shop name/admin contact
    @GetMapping
    public ResponseEntity<ApiResponse<ShopSettingsEntity>> getSettings() {
        ShopSettingsEntity settings = shopSettingsService.getSettings();
        return ResponseEntity.ok(new ApiResponse<>(true, "Settings retrieved successfully", settings));
    }

    // ADMIN only - update shop name, admin name/phone/notification-email anytime,
    // no application.properties edit or restart needed
    @PutMapping
    public ResponseEntity<ApiResponse<ShopSettingsEntity>> updateSettings(@RequestBody ShopSettingsEntity settings) {
        ShopSettingsEntity updated = shopSettingsService.updateSettings(settings);
        return ResponseEntity.ok(new ApiResponse<>(true, "Settings updated successfully", updated));
    }
}
