package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepo extends JpaRepository<ProductEntity, Long> {
    List<ProductEntity> findByProductNameContainingIgnoreCase(String productName);
}
