package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.ReleaseStockRequest;
import com.ecommerce.inventory.dto.ReserveStockRequest;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.entity.ReservationStatus;
import com.ecommerce.inventory.entity.StockReservation;
import com.ecommerce.inventory.exception.InsufficientStockException;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.StockReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private StockReservationRepository stockReservationRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Inventory sampleInventory;
    private ReserveStockRequest reserveRequest;
    private ReleaseStockRequest releaseRequest;

    @BeforeEach
    void setUp() {
        sampleInventory = Inventory.builder()
                .id(1L)
                .sku("PHONE-XYZ")
                .availableQuantity(50)
                .reservedQuantity(0)
                .build();

        reserveRequest = ReserveStockRequest.builder()
                .orderId("ORD-1001")
                .sku("PHONE-XYZ")
                .quantity(2)
                .build();

        releaseRequest = ReleaseStockRequest.builder()
                .orderId("ORD-1001")
                .sku("PHONE-XYZ")
                .quantity(2)
                .build();
    }

    @Test
    void reserveStock_ShouldReserveStockSuccessfully_WhenEnoughQuantity() {
        when(inventoryRepository.findBySkuWithPessimisticLock("PHONE-XYZ")).thenReturn(Optional.of(sampleInventory));

        boolean result = inventoryService.reserveStock(reserveRequest);

        assertThat(result).isTrue();
        assertThat(sampleInventory.getAvailableQuantity()).isEqualTo(48);
        assertThat(sampleInventory.getReservedQuantity()).isEqualTo(2);
        verify(stockReservationRepository, times(1)).save(any(StockReservation.class));
    }

    @Test
    void reserveStock_ShouldThrowInsufficientStockException_WhenNotEnoughStock() {
        sampleInventory.setAvailableQuantity(1);
        when(inventoryRepository.findBySkuWithPessimisticLock("PHONE-XYZ")).thenReturn(Optional.of(sampleInventory));

        assertThatThrownBy(() -> inventoryService.reserveStock(reserveRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void releaseStock_ShouldReleaseStockSuccessfully_WhenReservationExists() {
        StockReservation reservation = StockReservation.builder()
                .id(10L)
                .orderId("ORD-1001")
                .sku("PHONE-XYZ")
                .quantity(2)
                .status(ReservationStatus.RESERVED)
                .build();

        sampleInventory.setAvailableQuantity(48);
        sampleInventory.setReservedQuantity(2);

        when(stockReservationRepository.findByOrderIdAndSkuAndStatus("ORD-1001", "PHONE-XYZ", ReservationStatus.RESERVED))
                .thenReturn(Optional.of(reservation));
        when(inventoryRepository.findBySkuWithPessimisticLock("PHONE-XYZ")).thenReturn(Optional.of(sampleInventory));

        boolean result = inventoryService.releaseStock(releaseRequest);

        assertThat(result).isTrue();
        assertThat(sampleInventory.getAvailableQuantity()).isEqualTo(50);
        assertThat(sampleInventory.getReservedQuantity()).isEqualTo(0);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.RELEASED);
    }
}
