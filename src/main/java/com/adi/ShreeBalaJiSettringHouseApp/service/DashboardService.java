package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.dto.AdminDashboardResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.CustomerDashboardResponse;
import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RequestStatus;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.InvoiceRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ProductRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.RentalRequestRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private RentalRequestRepo rentalRequestRepo;

    @Autowired
    private InvoiceRepo invoiceRepo;

    public AdminDashboardResponse getAdminDashboard() {
        long totalCustomers = customerRepo.count();
        long totalProducts = productRepo.count();
        
        List<RentalRequestEntity> allRequests = rentalRequestRepo.findAll();
        long totalPendingRequests = allRequests.stream()
                .filter(req -> req.getStatus() == RequestStatus.PENDING)
                .count();

        long totalInvoices = invoiceRepo.count();

        List<RentalRequestEntity> recentRequests = allRequests.stream()
                .sorted(Comparator.comparing(RentalRequestEntity::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());

        return new AdminDashboardResponse(
                totalCustomers,
                totalProducts,
                totalPendingRequests,
                totalInvoices,
                recentRequests
        );
    }

    public CustomerDashboardResponse getCustomerDashboard(String email) {
        CustomerEntity customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));

        List<RentalRequestEntity> myRequests = rentalRequestRepo.findByCustomerEntity(customer);
        long totalMyRequests = myRequests.size();
        
        long totalPendingRequests = myRequests.stream()
                .filter(req -> req.getStatus() == RequestStatus.PENDING)
                .count();

        long totalApprovedRequests = myRequests.stream()
                .filter(req -> req.getStatus() == RequestStatus.DELIVERED)
                .count();

        List<InvoiceEntity> myInvoices = invoiceRepo.findByCustomerEntity(customer);
        double totalSpent = myInvoices.stream()
                .mapToDouble(InvoiceEntity::getTotalPrice)
                .sum();

        List<InvoiceEntity> recentInvoices = myInvoices.stream()
                .sorted(Comparator.comparing(InvoiceEntity::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());

        List<RentalRequestEntity> recentRequests = myRequests.stream()
                .sorted(Comparator.comparing(RentalRequestEntity::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());

        return new CustomerDashboardResponse(
                totalMyRequests,
                totalPendingRequests,
                totalApprovedRequests,
                totalSpent,
                recentInvoices,
                recentRequests
        );
    }
}
