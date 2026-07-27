package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.ReservationStatus;
import com.ecommerce.inventory.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByOrderIdAndSkuAndStatus(String orderId, String sku, ReservationStatus status);

    boolean existsByOrderIdAndSkuAndStatus(String orderId, String sku, ReservationStatus status);
}
