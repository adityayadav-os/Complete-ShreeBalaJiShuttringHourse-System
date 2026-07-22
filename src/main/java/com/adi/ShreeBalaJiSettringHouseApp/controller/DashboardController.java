package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.AdminDashboardResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.CustomerDashboardResponse;
import com.adi.ShreeBalaJiSettringHouseApp.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminDashboard() {
        AdminDashboardResponse dashboard = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(new ApiResponse<>(true, "Admin dashboard retrieved successfully", dashboard));
    }

    @GetMapping("/customer")
    public ResponseEntity<ApiResponse<CustomerDashboardResponse>> getCustomerDashboard(Authentication authentication) {
        CustomerDashboardResponse dashboard = dashboardService.getCustomerDashboard(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer dashboard retrieved successfully", dashboard));
    }
}
