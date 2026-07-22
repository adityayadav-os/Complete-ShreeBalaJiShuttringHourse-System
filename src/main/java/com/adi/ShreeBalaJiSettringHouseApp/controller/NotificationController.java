package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.NotificationEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CustomerRepo customerRepo;

    // Admin dashboard: registrations, logins, new requests
    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<List<NotificationEntity>>> adminNotifications() {
        List<NotificationEntity> notifications = notificationService.getAdminNotifications();
        return ResponseEntity.ok(new ApiResponse<>(true, "Admin notifications retrieved successfully", notifications));
    }

    // Customer dashboard: delivery confirmations, rejections, payment updates
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<NotificationEntity>>> myNotifications(Authentication authentication) {
        CustomerEntity customer = customerRepo.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));
        List<NotificationEntity> notifications = notificationService.getCustomerNotifications(customer);
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer notifications retrieved successfully", notifications));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationEntity>> markRead(@PathVariable Long id) {
        NotificationEntity updated = notificationService.markAsRead(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Notification marked as read", updated));
    }
}
