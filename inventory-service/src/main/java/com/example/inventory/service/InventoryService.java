package com.example.inventory.service;

import com.example.inventory.entity.InventoryEntity;
import com.example.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public boolean reserve(String productCode, int quantity) {
        InventoryEntity inventory = inventoryRepository.findByProductCode(productCode)
                .orElseGet(() -> {
                    InventoryEntity entity = new InventoryEntity();
                    entity.setProductCode(productCode);
                    entity.setAvailableQuantity(100);
                    return inventoryRepository.save(entity);
                });

        if (inventory.getAvailableQuantity() < quantity) {
            return false;
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);
        return true;
    }
}
