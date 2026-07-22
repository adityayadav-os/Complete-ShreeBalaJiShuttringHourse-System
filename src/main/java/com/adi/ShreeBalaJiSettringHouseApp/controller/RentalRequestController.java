package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;
import com.adi.ShreeBalaJiSettringHouseApp.service.RentalRequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class RentalRequestController {

    @Autowired
    private RentalRequestService rentalRequestService;

    // Customer (logged in) submits a request for material:
    // name, address, phone, fatherName, neededDate, neededTime, requestedPatree/Bally/Chahali/Phrma
    @PostMapping
    public ResponseEntity<ApiResponse<RentalRequestEntity>> create(@Valid @RequestBody RentalRequestEntity request, Authentication authentication) {
        RentalRequestEntity created = rentalRequestService.createRequest(authentication.getName(), request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Rental request submitted successfully", created));
    }

    // Customer views their own requests
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<RentalRequestEntity>>> myRequests(Authentication authentication) {
        List<RentalRequestEntity> requests = rentalRequestService.getByCustomerEmail(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "My requests retrieved successfully", requests));
    }

    // Admin/Staff view all requests
    @GetMapping
    public ResponseEntity<ApiResponse<List<RentalRequestEntity>>> all() {
        List<RentalRequestEntity> requests = rentalRequestService.getAll();
        return ResponseEntity.ok(new ApiResponse<>(true, "All requests retrieved successfully", requests));
    }

    // Admin/Staff view only pending requests
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<RentalRequestEntity>>> pending() {
        List<RentalRequestEntity> requests = rentalRequestService.getPending();
        return ResponseEntity.ok(new ApiResponse<>(true, "Pending requests retrieved successfully", requests));
    }

    // Admin/Staff mark a request delivered - pick which product/stock row to deduct from.
    // e.g. PUT /api/requests/5/deliver?productId=1
    @PutMapping("/{id}/deliver")
    public ResponseEntity<ApiResponse<InvoiceEntity>> deliver(@PathVariable Long id, @RequestParam Long productId) {
        InvoiceEntity invoice = rentalRequestService.deliverRequest(id, productId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Request delivered and invoice generated successfully", invoice));
    }

    // Admin/Staff reject a request. Optional body: { "reason": "..." }
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RentalRequestEntity>> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        RentalRequestEntity rejected = rentalRequestService.rejectRequest(id, reason);
        return ResponseEntity.ok(new ApiResponse<>(true, "Request rejected", rejected));
    }
}
