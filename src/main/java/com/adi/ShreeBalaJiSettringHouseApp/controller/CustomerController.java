package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerEntity>>> getAll() {
        List<CustomerEntity> customers = customerService.findByAll();
        return ResponseEntity.ok(new ApiResponse<>(true, "Customers retrieved successfully", customers));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> getById(@PathVariable Long id) {
        CustomerEntity customer = customerService.findById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer retrieved successfully", customer));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerEntity>> add(@RequestBody CustomerEntity customer) {
        CustomerEntity created = customerService.addCustomer(customer);
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> update(@PathVariable Long id, @RequestBody CustomerEntity customer) {
        CustomerEntity updated = customerService.updateCustomer(id, customer);
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Customer deleted successfully", null));
    }
}
