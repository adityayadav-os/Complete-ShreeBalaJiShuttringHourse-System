package com.adi.ShreeBalaJiSettringHouseApp.repository;

import com.adi.ShreeBalaJiSettringHouseApp.entity.ShopSettingsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShopSettingsRepo extends JpaRepository<ShopSettingsEntity, Long> {
}
