package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ProductEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ShopNameMismatchException;
import com.adi.ShreeBalaJiSettringHouseApp.service.ProductService;
import com.adi.ShreeBalaJiSettringHouseApp.service.ShopSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ShopSettingsService shopSettingsService;

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductEntity>>> viewStock(@RequestParam String shopName) {
        String configuredShopName = shopSettingsService.getSettings().getShopName();
        if (shopName == null || !shopName.trim().equalsIgnoreCase(configuredShopName.trim())) {
            throw new ShopNameMismatchException("Shop name doesn't match. Please check the name and try again.");
        }
        List<ProductEntity> products = productService.findByAll();
        return ResponseEntity.ok(new ApiResponse<>(true, "Public stock retrieved successfully", products));
    }
}
