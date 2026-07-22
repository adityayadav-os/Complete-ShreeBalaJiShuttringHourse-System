package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.ReturnBillEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnBillRepo extends JpaRepository<ReturnBillEntity, Long> {
    List<ReturnBillEntity> findByInvoiceEntityId(Long invoiceId);
}
