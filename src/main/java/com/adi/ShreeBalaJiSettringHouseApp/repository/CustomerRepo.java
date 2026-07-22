package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface CustomerRepo extends JpaRepository<CustomerEntity, Long> {
    List<CustomerEntity>findByName(String name);
    Optional<CustomerEntity> findByEmail(String email);
    boolean existsByEmail(String email);
}
