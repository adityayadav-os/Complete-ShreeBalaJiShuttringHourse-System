package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ProductEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RequestStatus;
import com.adi.ShreeBalaJiSettringHouseApp.exception.InvalidRequestStateException;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.InvoiceRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ProductRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.RentalRequestRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RentalRequestService {

    @Autowired
    private RentalRequestRepo rentalRequestRepo;

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private InvoiceRepo invoiceRepo;

    @Autowired
    private NotificationService notificationService;

    // Customer (logged in) submits a request for material
    public RentalRequestEntity createRequest(String customerEmail, RentalRequestEntity request) {
        CustomerEntity customer = customerRepo.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));

        request.setId(null);
        request.setCustomerEntity(customer);
        request.setStatus(RequestStatus.PENDING);
        request.setInvoiceEntity(null);

        // Update customer details if they are missing or if the request provides new ones
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            customer.setPhone(request.getPhone());
        }
        if (request.getAddress() != null && !request.getAddress().isEmpty()) {
            customer.setAddress(request.getAddress());
        }
        if (request.getFatherName() != null && !request.getFatherName().isEmpty()) {
            customer.setFatherName(request.getFatherName());
        }
        customerRepo.save(customer);

        RentalRequestEntity saved = rentalRequestRepo.save(request);

        notificationService.notifyAdminDashboardOnly(
                "New material request from " + customer.getName() + " (" + customer.getPhone() + ") needed on " + request.getNeededDate()
        );

        return saved;
    }

    public List<RentalRequestEntity> getByCustomerEmail(String email) {
        CustomerEntity customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));
        return rentalRequestRepo.findByCustomerEntity(customer);
    }

    public List<RentalRequestEntity> getAll() {
        return rentalRequestRepo.findAll();
    }

    public List<RentalRequestEntity> getPending() {
        return rentalRequestRepo.findByStatus(RequestStatus.PENDING);
    }

    // Admin marks the request delivered: deducts stock from the chosen product
    // record and creates the InvoiceEntity (return date/price still filled in later,
    // exactly like the existing invoice flow).
    public InvoiceEntity deliverRequest(Long requestId, Long productId) {
        RentalRequestEntity request = rentalRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found with id = " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException("Request is already " + request.getStatus());
        }

        ProductEntity product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id = " + productId));

        deductStock(product, request);
        productRepo.save(product);

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setCustomerEntity(request.getCustomerEntity());
        invoice.setProductEntity(product);
        invoice.setStartingDate(request.getNeededDate());
        invoice.setRentedPatree(request.getRequestedPatree());
        invoice.setRentedBally(request.getRequestedBally());
        invoice.setRentedChahali(request.getRequestedChahali());
        invoice.setRentedPhrma(request.getRequestedPhrma());
        InvoiceEntity savedInvoice = invoiceRepo.save(invoice);

        request.setStatus(RequestStatus.DELIVERED);
        request.setInvoiceEntity(savedInvoice);
        rentalRequestRepo.save(request);

        CustomerEntity customer = request.getCustomerEntity();
        notificationService.notifyCustomer(
                customer,
                "Your material has been delivered. Please return the goods on the agreed date to settle your invoice. "
                        + notificationService.getShopAndAdminSignature()
        );

        return savedInvoice;
    }

    public RentalRequestEntity rejectRequest(Long requestId, String reason) {
        RentalRequestEntity request = rentalRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found with id = " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException("Request is already " + request.getStatus());
        }

        request.setStatus(RequestStatus.REJECTED);
        RentalRequestEntity saved = rentalRequestRepo.save(request);

        String msg = "Your material request has been rejected."
                + (reason != null && !reason.isBlank() ? " Reason: " + reason : "");
        notificationService.notifyCustomer(request.getCustomerEntity(), msg);

        return saved;
    }

    private double parseQty(String value) {
        try {
            return value != null ? Double.parseDouble(value) : 0.0;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void deductStock(ProductEntity product, RentalRequestEntity request) {
        double patreeAvailable = parseQty(product.getPatree());
        double ballyAvailable = parseQty(product.getBally());
        double chahaliAvailable = parseQty(product.getChahali());
        double phrmaAvailable = parseQty(product.getPhrma());

        double patreeReq = request.getRequestedPatree() != null ? request.getRequestedPatree() : 0.0;
        double ballyReq = request.getRequestedBally() != null ? request.getRequestedBally() : 0.0;
        double chahaliReq = request.getRequestedChahali() != null ? request.getRequestedChahali() : 0.0;
        double phrmaReq = request.getRequestedPhrma() != null ? request.getRequestedPhrma() : 0.0;

        // Removed the InsufficientStockException check as per user request to allow negative stock (renting out more than available)

        product.setPatree(String.valueOf(patreeAvailable - patreeReq));
        product.setBally(String.valueOf(ballyAvailable - ballyReq));
        product.setChahali(String.valueOf(chahaliAvailable - chahaliReq));
        product.setPhrma(String.valueOf(phrmaAvailable - phrmaReq));
    }
}
