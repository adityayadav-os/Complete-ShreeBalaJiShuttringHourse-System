package com.adi.ShreeBalaJiSettringHouseApp.controller;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.ManualInvoiceRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.PaymentUpdateRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.ReturnItemsRequest;
import com.adi.ShreeBalaJiSettringHouseApp.entity.InvoiceEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ReturnBillEntity;
import com.adi.ShreeBalaJiSettringHouseApp.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
    @Autowired
    private InvoiceService invoiceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceEntity>>> getByAll(){
        List<InvoiceEntity> invoices = invoiceService.getByAll();
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoices retrieved successfully", invoices));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceEntity>> getById(@PathVariable Long id){
        Optional<InvoiceEntity> invoice = invoiceService.getById(id);
        return invoice.map(value -> ResponseEntity.ok(new ApiResponse<>(true, "Invoice retrieved successfully", value)))
                .orElseGet(() -> ResponseEntity.status(404).body(new ApiResponse<>(false, "Invoice not found", null)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceEntity>> addInvoice(@RequestBody InvoiceEntity invoiceEntity){
        InvoiceEntity created = invoiceService.AddInvoice(invoiceEntity);
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice created successfully", created));
    }

    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<InvoiceEntity>> createManualInvoice(@RequestBody ManualInvoiceRequest request){
        InvoiceEntity created = invoiceService.createManualInvoice(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Manual invoice generated successfully", created));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<ApiResponse<InvoiceEntity>> processPartialReturn(@PathVariable Long id, @RequestBody ReturnItemsRequest request){
        InvoiceEntity updated = invoiceService.processPartialReturn(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Return processed and bill generated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> DeleteInvoice(@PathVariable Long id){
        invoiceService.deteleInvoice(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice deleted successfully", null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceEntity>> UpdateInvoice(@PathVariable Long id, @RequestBody InvoiceEntity invoiceEntity){
        InvoiceEntity updated = invoiceService.updateInvoice(id, invoiceEntity);
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice updated successfully", updated));
    }

    // Admin marks payment done/partial. Body: { "amountPaid": 5000, "status": "PAID" }
    @PutMapping("/{id}/payment")
    public ResponseEntity<ApiResponse<InvoiceEntity>> updatePayment(@PathVariable Long id, @Valid @RequestBody PaymentUpdateRequest paymentUpdateRequest){
        InvoiceEntity updated = invoiceService.markPayment(id, paymentUpdateRequest);
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment updated successfully", updated));
    }

    @GetMapping("/{id}/bills")
    public ResponseEntity<ApiResponse<List<ReturnBillEntity>>> getReturnBills(@PathVariable Long id){
        List<ReturnBillEntity> bills = invoiceService.getReturnBillsForInvoice(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Return bills fetched successfully", bills));
    }

    @GetMapping("/returns/all")
    public ResponseEntity<ApiResponse<List<ReturnBillEntity>>> getAllReturnBills(){
        List<ReturnBillEntity> bills = invoiceService.getAllReturnBills();
        return ResponseEntity.ok(new ApiResponse<>(true, "All return bills fetched successfully", bills));
    }
}
