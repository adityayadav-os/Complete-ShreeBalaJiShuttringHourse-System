package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ManualInvoiceRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.PaymentUpdateRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.ReturnItemsRequest;
import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.PaymentStatus;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ProductEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.UserEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.Role;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.InvoiceRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ProductRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ReturnBillRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.UserRepo;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ReturnBillEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {
    @Autowired
    private InvoiceRepo invoiceRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private ReturnBillRepo returnBillRepo;

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<InvoiceEntity>getByAll(){
        List<InvoiceEntity> invoices = invoiceRepo.findAll();
        for (InvoiceEntity invoice : invoices) {
            if (invoice.getLocalDate() == null) {
                // Dynamically calculate running totals for active invoices so dashboard is always up-to-date
                recalculateInvoiceTotalAndBalance(invoice);
            }
        }
        return invoices;
    }
    public Optional<InvoiceEntity> getById(Long id){
        return invoiceRepo.findById(id);
    }

    public InvoiceEntity AddInvoice(InvoiceEntity invoiceEntity){
    if(invoiceEntity.getProductEntity() != null && invoiceEntity.getProductEntity().getId() != null) {
        Long productId = invoiceEntity.getProductEntity().getId();
        ProductEntity completeProduct = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        invoiceEntity.setProductEntity(completeProduct);
    }

    if(invoiceEntity.getCustomerEntity() != null && invoiceEntity.getCustomerEntity().getId() != null) {
        Long customerId = invoiceEntity.getCustomerEntity().getId();
        CustomerEntity completeCustomer = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        invoiceEntity.setCustomerEntity(completeCustomer);
    }

    invoiceEntity.calculateTotalDays();
    invoiceEntity.calculateTotalPrice();

    return invoiceRepo.save(invoiceEntity);
}
    public void deteleInvoice(Long id){
        InvoiceEntity invoiceEntity1=invoiceRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Invoice not found with id = "+id));
        invoiceRepo.delete(invoiceEntity1);
    }
    private void recalculateInvoiceTotalAndBalance(InvoiceEntity invoice) {
        java.util.List<ReturnBillEntity> returnBills = returnBillRepo.findByInvoiceEntityId(invoice.getId());
        double total = 0.0;
        if (returnBills != null) {
            for (ReturnBillEntity bill : returnBills) {
                total += bill.getBillAmount() != null ? bill.getBillAmount() : 0.0;
            }
        }
        
        double costPerDay = 0.0;
        if (invoice.getRentedPatree() != null) costPerDay += invoice.getRentedPatree() * 0.60;
        if (invoice.getRentedBally() != null) costPerDay += invoice.getRentedBally() * 10.0;
        if (invoice.getRentedChahali() != null) costPerDay += invoice.getRentedChahali() * 8.0;
        if (invoice.getRentedPhrma() != null) costPerDay += invoice.getRentedPhrma() * 20.0;
        
        if (invoice.getStartingDate() != null) {
            java.time.LocalDate endDate = invoice.getLocalDate() != null ? invoice.getLocalDate() : java.time.LocalDate.now();
            long days = java.time.temporal.ChronoUnit.DAYS.between(invoice.getStartingDate(), endDate);
            long totalDays = days < 1 ? 1 : days;
            
            // Set totalDays so the UI can accurately display running total days
            invoice.setTotalDays(totalDays);
            
            total += costPerDay * totalDays;
        }
        
        invoice.setTotalPrice(total);
        double paid = invoice.getAmountPaid() != null ? invoice.getAmountPaid() : 0.0;
        invoice.setBalanceAmount(Math.max(0, total - paid));
        
        if (invoice.getBalanceAmount() <= 0 && paid > 0) {
            invoice.setPaymentStatus(PaymentStatus.PAID);
        } else if (paid > 0) {
            invoice.setPaymentStatus(PaymentStatus.PARTIAL);
        } else {
            invoice.setPaymentStatus(PaymentStatus.PENDING);
        }
    }

    public InvoiceEntity updateInvoice(Long id,InvoiceEntity invoiceEntity){
        InvoiceEntity invoiceEntity1=invoiceRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Invoice not found with id = "+id));
        if (invoiceEntity.getStartingDate() != null) {
            invoiceEntity1.setStartingDate(invoiceEntity.getStartingDate());
        }
        invoiceEntity1.setLocalDate(invoiceEntity.getLocalDate());
        
        recalculateInvoiceTotalAndBalance(invoiceEntity1);
        
        return invoiceRepo.save(invoiceEntity1);
    }

    public InvoiceEntity createManualInvoice(ManualInvoiceRequest request) {
        CustomerEntity customer;
        
        String emailToUse = request.getCustomerPhone() != null && !request.getCustomerPhone().isEmpty() ? request.getCustomerPhone() + "@walkin.com" : request.getCustomerName().replaceAll("\\s+", "").toLowerCase() + "@walkin.com";
        
        Optional<UserEntity> existingUser = userRepo.findByEmail(emailToUse);
        if (existingUser.isPresent()) {
            customer = customerRepo.findByEmail(emailToUse)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer account error"));
        } else {
            UserEntity walkinUser = new UserEntity();
            walkinUser.setName(request.getCustomerName());
            walkinUser.setEmail(emailToUse);
            walkinUser.setPassword(passwordEncoder.encode("walkin123"));
            walkinUser.setRole(Role.CUSTOMER);
            userRepo.save(walkinUser);

            customer = new CustomerEntity();
            customer.setName(request.getCustomerName());
            customer.setEmail(emailToUse);
            customer.setPhone(request.getCustomerPhone());
            customer.setAddress(request.getCustomerAddress());
            customer = customerRepo.save(customer);
        }

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setCustomerEntity(customer);
        invoice.setStartingDate(request.getStartingDate() != null ? request.getStartingDate() : java.time.LocalDate.now());
        invoice.setLocalDate(request.getReturnDate());
        
        invoice.setRentedPatree(request.getRentedPatree());
        invoice.setRentedBally(request.getRentedBally());
        invoice.setRentedChahali(request.getRentedChahali());
        invoice.setRentedPhrma(request.getRentedPhrma());
        
        invoice.setBalanceAmount(0.0);
        invoice.setAmountPaid(0.0);
        invoice.setPaymentStatus(PaymentStatus.PENDING);

        if (invoice.getLocalDate() != null) {
            long days = ChronoUnit.DAYS.between(invoice.getStartingDate(), invoice.getLocalDate());
            double totalDays = (days < 1) ? 1.0 : (double) days;
            invoice.setTotalDays((long) totalDays);

            double costPerDay = 0.0;
            if (invoice.getRentedPatree() != null) {
                costPerDay += invoice.getRentedPatree() * 0.60;
            }
            if (invoice.getRentedBally() != null) {
                costPerDay += invoice.getRentedBally() * 10.0;
            }
            if (invoice.getRentedChahali() != null) {
                costPerDay += invoice.getRentedChahali() * 8.0;
            }
            if (invoice.getRentedPhrma() != null) {
                costPerDay += invoice.getRentedPhrma() * 20.0;
            }

            double newTotalPrice = costPerDay * totalDays;
            invoice.setTotalPrice(newTotalPrice);
            invoice.setBalanceAmount(newTotalPrice);
        }

        return invoiceRepo.save(invoice);
    }

    public InvoiceEntity processPartialReturn(Long invoiceId, ReturnItemsRequest request) {
        InvoiceEntity invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id = " + invoiceId));
        
        if (invoice.getLocalDate() != null) {
            throw new IllegalArgumentException("This invoice is already fully returned/closed.");
        }

        double patreeReturned = request.getReturnedPatree() != null ? request.getReturnedPatree() : 0.0;
        double ballyReturned = request.getReturnedBally() != null ? request.getReturnedBally() : 0.0;
        double chahaliReturned = request.getReturnedChahali() != null ? request.getReturnedChahali() : 0.0;
        double phrmaReturned = request.getReturnedPhrma() != null ? request.getReturnedPhrma() : 0.0;

        // Validation: cannot return more than currently rented
        double currentPatree = invoice.getRentedPatree() != null ? invoice.getRentedPatree() : 0.0;
        double currentBally = invoice.getRentedBally() != null ? invoice.getRentedBally() : 0.0;
        double currentChahali = invoice.getRentedChahali() != null ? invoice.getRentedChahali() : 0.0;
        double currentPhrma = invoice.getRentedPhrma() != null ? invoice.getRentedPhrma() : 0.0;

        if (patreeReturned > currentPatree || ballyReturned > currentBally ||
            chahaliReturned > currentChahali || phrmaReturned > currentPhrma) {
            throw new IllegalArgumentException("Cannot return more items than currently rented.");
        }

        // Calculate days between start date and return date
        LocalDate returnDate = request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(invoice.getStartingDate(), returnDate);
        double totalDays = (days < 1) ? 1.0 : (double) days;

        // Calculate price for only the returned items
        double costPerDay = (patreeReturned * 0.60) + (ballyReturned * 10.0) + (chahaliReturned * 8.0) + (phrmaReturned * 20.0);
        double billForReturnedItems = costPerDay * totalDays;

        // Price recalculation is handled centrally now

        // Create a separate ReturnBill (Invoice) for this specific return transaction
        ReturnBillEntity returnBill = new ReturnBillEntity();
        returnBill.setInvoiceEntity(invoice);
        returnBill.setReturnDate(returnDate);
        returnBill.setReturnedPatree(patreeReturned);
        returnBill.setReturnedBally(ballyReturned);
        returnBill.setReturnedChahali(chahaliReturned);
        returnBill.setReturnedPhrma(phrmaReturned);
        returnBill.setBillingDays(Long.valueOf((long) totalDays));
        returnBill.setBillAmount(billForReturnedItems);
        returnBillRepo.save(returnBill);

        // Deduct from currently rented
        invoice.setRentedPatree(currentPatree - patreeReturned);
        invoice.setRentedBally(currentBally - ballyReturned);
        invoice.setRentedChahali(currentChahali - chahaliReturned);
        invoice.setRentedPhrma(currentPhrma - phrmaReturned);

        // Add back to shop stock (ProductEntity)
        if (invoice.getProductEntity() != null) {
            ProductEntity product = invoice.getProductEntity();
            try {
                double stockPatree = product.getPatree() != null ? Double.parseDouble(product.getPatree()) : 0;
                double stockBally = product.getBally() != null ? Double.parseDouble(product.getBally()) : 0;
                double stockChahali = product.getChahali() != null ? Double.parseDouble(product.getChahali()) : 0;
                double stockPhrma = product.getPhrma() != null ? Double.parseDouble(product.getPhrma()) : 0;

                product.setPatree(String.valueOf(stockPatree + patreeReturned));
                product.setBally(String.valueOf(stockBally + ballyReturned));
                product.setChahali(String.valueOf(stockChahali + chahaliReturned));
                product.setPhrma(String.valueOf(stockPhrma + phrmaReturned));
                
                productRepo.save(product);
            } catch (Exception ignored) {
            }
        }

        // Check if fully closed
        if (invoice.getRentedPatree() == 0 && invoice.getRentedBally() == 0 &&
            invoice.getRentedChahali() == 0 && invoice.getRentedPhrma() == 0) {
            invoice.setLocalDate(returnDate); // Mark fully closed
        }

        recalculateInvoiceTotalAndBalance(invoice);

        return invoiceRepo.save(invoice);
    }

    // Admin marks a payment (full or partial) - notifies the customer by email + dashboard
    public InvoiceEntity markPayment(Long id, PaymentUpdateRequest paymentUpdate){
        InvoiceEntity invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id = " + id));

        double total = invoice.getTotalPrice() != null ? invoice.getTotalPrice() : 0.0;
        double newlyPaid = paymentUpdate.getAmountPaid() != null ? paymentUpdate.getAmountPaid() : 0.0;
        double previouslyPaid = invoice.getAmountPaid() != null ? invoice.getAmountPaid() : 0.0;
        
        double newTotalPaid = previouslyPaid + newlyPaid;
        double balance = total - newTotalPaid;
        if (balance < 0) balance = 0.0;

        invoice.setAmountPaid(newTotalPaid);
        invoice.setBalanceAmount(balance);
        invoice.setPaymentMode(paymentUpdate.getMode());

        PaymentStatus status;
        if (balance <= 0 && newTotalPaid > 0) {
            status = PaymentStatus.PAID;
        } else if (newTotalPaid > 0) {
            status = PaymentStatus.PARTIAL;
        } else {
            status = PaymentStatus.PENDING;
        }
        
        invoice.setPaymentStatus(status);
        InvoiceEntity saved = invoiceRepo.save(invoice);

        if (invoice.getCustomerEntity() != null) {
            String modeStr = paymentUpdate.getMode() != null ? paymentUpdate.getMode() : "Not specified";
            notificationService.sendPaymentNotification(
                    invoice.getCustomerEntity().getEmail(),
                    newlyPaid,
                    balance,
                    modeStr
            );
        }
        return saved;
    }

    public List<ReturnBillEntity> getReturnBillsForInvoice(Long invoiceId) {
        return returnBillRepo.findByInvoiceEntityId(invoiceId);
    }

    public List<ReturnBillEntity> getAllReturnBills() {
        return returnBillRepo.findAll();
    }
}
