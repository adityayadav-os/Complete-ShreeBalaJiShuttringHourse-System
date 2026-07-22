package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.NotificationEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RecipientType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findByRecipientTypeOrderByCreatedAtDesc(RecipientType recipientType);
    List<NotificationEntity> findByCustomerEntityOrderByCreatedAtDesc(CustomerEntity customerEntity);
}
