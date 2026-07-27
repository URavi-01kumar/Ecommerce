package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.ReleaseStockRequest;
import com.ecommerce.inventory.dto.ReserveStockRequest;

import java.util.List;

public interface InventoryService {

    InventoryResponse addOrUpdateStock(InventoryRequest request);

    InventoryResponse getStockBySku(String sku);

    List<InventoryResponse> checkStockForSkus(List<String> skus);

    boolean reserveStock(ReserveStockRequest request);

    boolean releaseStock(ReleaseStockRequest request);
}
