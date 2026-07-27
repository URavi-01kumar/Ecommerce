package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.ReleaseStockRequest;
import com.ecommerce.inventory.dto.ReserveStockRequest;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponse> addOrUpdateStock(@Valid @RequestBody InventoryRequest request) {
        InventoryResponse response = inventoryService.addOrUpdateStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{sku}")
    public ResponseEntity<InventoryResponse> getStockBySku(@PathVariable("sku") String sku) {
        InventoryResponse response = inventoryService.getStockBySku(sku);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reserve")
    public ResponseEntity<Map<String, Object>> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        boolean success = inventoryService.reserveStock(request);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "orderId", request.getOrderId(),
                "sku", request.getSku(),
                "reservedQuantity", request.getQuantity()
        ));
    }

    @PostMapping("/release")
    public ResponseEntity<Map<String, Object>> releaseStock(@Valid @RequestBody ReleaseStockRequest request) {
        boolean success = inventoryService.releaseStock(request);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "orderId", request.getOrderId(),
                "sku", request.getSku(),
                "releasedQuantity", request.getQuantity()
        ));
    }
}
