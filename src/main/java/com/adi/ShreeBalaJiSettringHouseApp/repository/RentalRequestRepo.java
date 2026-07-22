package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RentalRequestEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRequestRepo extends JpaRepository<RentalRequestEntity, Long> {
    List<RentalRequestEntity> findByStatus(RequestStatus status);
    List<RentalRequestEntity> findByCustomerEntity(CustomerEntity customerEntity);
}
