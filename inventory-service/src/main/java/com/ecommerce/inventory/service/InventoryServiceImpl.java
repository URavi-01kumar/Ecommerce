package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.ReleaseStockRequest;
import com.ecommerce.inventory.dto.ReserveStockRequest;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.entity.ReservationStatus;
import com.ecommerce.inventory.entity.StockReservation;
import com.ecommerce.inventory.exception.InsufficientStockException;
import com.ecommerce.inventory.exception.ResourceNotFoundException;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockReservationRepository stockReservationRepository;

    @Override
    @Transactional
    public InventoryResponse addOrUpdateStock(InventoryRequest request) {
        Inventory inventory = inventoryRepository.findBySku(request.getSku())
                .orElseGet(() -> Inventory.builder()
                        .sku(request.getSku())
                        .availableQuantity(0)
                        .reservedQuantity(0)
                        .build());

        inventory.setAvailableQuantity(request.getAvailableQuantity());
        Inventory saved = inventoryRepository.save(inventory);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getStockBySku(String sku) {
        Inventory inventory = inventoryRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + sku));

        return mapToResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> checkStockForSkus(List<String> skus) {
        return inventoryRepository.findBySkuIn(skus).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean reserveStock(ReserveStockRequest request) {
        // Use Pessimistic Lock (SELECT ... FOR UPDATE) to prevent race conditions
        Inventory inventory = inventoryRepository.findBySkuWithPessimisticLock(request.getSku())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + request.getSku()));

        if (inventory.getAvailableQuantity() < request.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for SKU '" + request.getSku() +
                    "'. Required: " + request.getQuantity() + ", Available: " + inventory.getAvailableQuantity());
        }

        // Deduct available, add to reserved
        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - request.getQuantity());
        inventory.setReservedQuantity(inventory.getReservedQuantity() + request.getQuantity());
        inventoryRepository.save(inventory);

        // Record stock reservation for Saga tracking
        StockReservation reservation = StockReservation.builder()
                .orderId(request.getOrderId())
                .sku(request.getSku())
                .quantity(request.getQuantity())
                .status(ReservationStatus.RESERVED)
                .build();
        stockReservationRepository.save(reservation);

        return true;
    }

    @Override
    @Transactional
    public boolean releaseStock(ReleaseStockRequest request) {
        StockReservation reservation = stockReservationRepository.findByOrderIdAndSkuAndStatus(
                request.getOrderId(), request.getSku(), ReservationStatus.RESERVED)
                .orElse(null);

        if (reservation == null) {
            // Already released or never reserved
            return true;
        }

        Inventory inventory = inventoryRepository.findBySkuWithPessimisticLock(request.getSku())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + request.getSku()));

        // Return reserved stock back to available stock
        inventory.setAvailableQuantity(inventory.getAvailableQuantity() + request.getQuantity());
        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - request.getQuantity()));
        inventoryRepository.save(inventory);

        reservation.setStatus(ReservationStatus.RELEASED);
        stockReservationRepository.save(reservation);

        return true;
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .sku(inventory.getSku())
                .availableQuantity(inventory.getAvailableQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .isInStock(inventory.getAvailableQuantity() > 0)
                .build();
    }
}
